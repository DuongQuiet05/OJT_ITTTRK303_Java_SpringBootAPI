package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.ticket.booking.BookingTicketRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.ticket.booking.BookingTicketResponseDTO;
import com.ra.base_spring_boot.dto.response.ticket.booking.OrderResponseDTO;
import com.ra.base_spring_boot.dto.response.ticket.booking.PaymentResponseDTO;
import com.ra.base_spring_boot.dto.response.ticket.booking.TicketResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.*;
import com.ra.base_spring_boot.model.enums.*;
import com.ra.base_spring_boot.repository.account.AccountRepo;
import com.ra.base_spring_boot.repository.payment.PaymentRepo;
import com.ra.base_spring_boot.repository.paymentProvider.PaymentProviderRepository;
import com.ra.base_spring_boot.repository.schedule.ScheduleRepo;
import com.ra.base_spring_boot.repository.seat.SeatRepo;
import com.ra.base_spring_boot.repository.ticket.*;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.services.TicketService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final ScheduleRepo scheduleRepo;
    private final SeatRepo seatRepo;
    private final TicketRepo ticketRepo;
    private final TicketSnapshotRepo snapshotRepo;
    private final BookingOrderRepo orderRepo;
    private final BookingOrderItemRepo orderItemRepo;
    private final PaymentRepo paymentRepo;
    private final PaymentProviderRepository providerRepo;
    private final AccountRepo accountRepo;

    private static final int CUT_OFF_MIN   = 30; // phút trước giờ chạy
    private static final int PAYMENT_TTL   = 10; // phút TTL thanh toán
    private final TicketStatusHistoryRepo ticketStatusHistoryRepo;

    @Override
    @Transactional
    public ApiResponse<BookingTicketResponseDTO> book(BookingTicketRequest req, AccountPrincipal principal) {
        Account account = resolveAccount(principal);

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new HttpBadRequest("Account is not active");
        }

        // lịch trình có mở không?
        Schedule sch = scheduleRepo.findOpenById(req.getScheduleId())
                .orElseThrow(() -> new HttpBadRequest("Schedule not open or not found"));
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoffAt  = sch.getDepartureTime().minusMinutes(CUT_OFF_MIN);
        LocalDateTime candidate = now.plusMinutes(PAYMENT_TTL);
        LocalDateTime expiresAt = candidate.isBefore(cutoffAt) ? candidate : cutoffAt;

        // nếu đặt vé quá sát thời gian thanh toán sẽ không đử thời gian
        if (!expiresAt.isAfter(now.plusSeconds(60))) {
            throw new HttpBadRequest("Not enough time to complete payment before cutoff");
        }

        // hết thời gian đặt vé quy định
        if (!now.isBefore(sch.getDepartureTime().minusMinutes(CUT_OFF_MIN))) {
            throw new HttpBadRequest("Booking closed (cutoff reached)");
        }

        // ghế đó có tồn tại không?
        if (req.getSeatIds() == null || req.getSeatIds().isEmpty()) {
            throw new HttpBadRequest("Seat list is empty");
        }
        for (Integer seatId : req.getSeatIds()) {
            // ghế đó có bị dísabled không?
            if (!seatRepo.isSeatUsableOnBus(seatId, sch.getBus().getId())) {
                throw new HttpBadRequest("Seat " + seatId + " not available on this bus");
            }

            // ghế đó đã được đặt chưa?
            if (ticketRepo.existsPaid(sch.getId(), seatId)) {
                throw new HttpBadRequest("Seat " + seatId + " already sold");
            }

            if (ticketRepo.existsPendingAlive(sch.getId(), seatId, now)) {
                throw new HttpBadRequest("Seat " + seatId + " is being held");
            }

        }

        // khi đặt nhiều ghế không được đặt trùng ghế
        Set<Integer> uniq = new HashSet<>(req.getSeatIds());
        if (uniq.size() != req.getSeatIds().size()) {
            throw new HttpBadRequest("Duplicated seatIds in request");
        }

        //  nếu thanh toán online thì bắt buộc cần chọn payment provider
        PaymentProvider provider = null;
        if (req.getPaymentMethod() == PaymentMethod.ONLINE) {
            if (req.getPaymentProviderId() == null) {
                throw new HttpBadRequest("paymentProviderId is required for ONLINE");
            }
            provider = providerRepo.findEnabledById(req.getPaymentProviderId())
                    .orElseThrow(() -> new HttpBadRequest("Payment provider not enabled"));
        }

        if (req.getPaymentMethod() == PaymentMethod.ONLINE && provider == null) {
            throw new HttpBadRequest("Payment provider not found");
        }



        // Tạo tickets (PENDING) + snapshot
        List<Ticket> created = new ArrayList<>();
        double total = 0d;

        for (Integer seatId : req.getSeatIds()) {
            Seat seat = seatRepo.findById(seatId)
                    .orElseThrow(() -> new HttpBadRequest("Seat not found: " + seatId));

            Ticket t = new Ticket();
            t.setSchedule(sch);
            t.setSeat(seat);
            t.setAccount(account);
            t.setDepartureTime(sch.getDepartureTime());
            t.setArrivalTime(sch.getArrivalTime());
            t.setSeatType(seat.getSeatType());
            t.setPrice(seat.getPriceForSeatType());
            t.setStatus(TicketStatus.PENDING);
            t.setExpiresAt(expiresAt);
            try {
                t = ticketRepo.save(t);
            } catch (DataIntegrityViolationException ex) {
                throw new HttpBadRequest("Seat " + seatId + " was just taken by someone else");
            }
            logHistory(t, TicketStatus.PENDING, TicketStatus.PENDING, account.getEmail(), "create pending ticket");

            created.add(t);
            total += t.getPrice();

            TicketSnapshot snap = new TicketSnapshot();
            snap.setTicket(t);
            snap.setRouteIdSnapshot(sch.getRoute().getId());
            snap.setCompanyIdSnapshot(sch.getBus().getCompany().getId());
            snap.setBusIdSnapshot(sch.getBus().getId());
            snap.setSeatNumberSnapshot(seat.getSeatNumberName());
            snap.setDepartureStationIdSnapshot(sch.getRoute().getDepartureStation().getId());
            snap.setArrivalStationIdSnapshot(sch.getRoute().getArrivalStation().getId());
            snap.setPriceSnapshot(t.getPrice());
            snapshotRepo.save(snap);
        }

        // Order nếu nhiều vé
        BookingOrder order = null;
        if (created.size() > 1) {
            order = new BookingOrder();
            order.setAccount(account);
            order.setStatus(OrderStatus.PENDING);
            order.setTotalAmount(total);
            order.setOrderCode(genOrderCode(account.getId()));
            order = orderRepo.save(order);

            for (Ticket t : created) {
                BookingOrderItem it = new BookingOrderItem();
                it.setOrder(order);
                it.setTicket(t);
                it.setAmount(t.getPrice());
                orderItemRepo.save(it);
            }
        }

        // Payment nếu ONLINE
        Payment payment = null;
        if (req.getPaymentMethod() == PaymentMethod.ONLINE) {
            payment = new Payment();
            payment.setPaymentMethod(PaymentMethod.ONLINE);
            payment.setStatus(PaymentStatus.PENDING);
            payment.setPaymentProvider(provider);
            payment.setAccount(account);

            if (order != null) {
                payment.setOrder(order);
                payment.setAmount(total);
            } else {
                payment.setTicket(created.get(0));
                payment.setAmount(created.get(0).getPrice());
            }
            payment = paymentRepo.save(payment);
        }

        //  Build response
        List<TicketResponseDTO> ticketDtos = created.stream().map(t ->
                TicketResponseDTO.builder()
                        .ticketId(t.getId())
                        .scheduleId(sch.getId())
                        .seatId(t.getSeat().getId())
                        .seatNumber(t.getSeat().getSeatNumberName())
                        .price(t.getPrice())
                        .status(t.getStatus())
                        .expiresAt(t.getExpiresAt())
                        .build()
        ).toList();

        OrderResponseDTO orderDto = (order == null) ? null :
                OrderResponseDTO.builder()
                        .orderId(order.getId())
                        .orderCode(order.getOrderCode())
                        .status(order.getStatus())
                        .totalAmount(order.getTotalAmount())
                        .totalTickets(ticketDtos.size())
                        .createdAt(order.getCreatedAt())
                        .build();

        PaymentResponseDTO payDto = null;
        if (payment != null) {
            payDto = PaymentResponseDTO.builder()
                    .paymentId(payment.getId())
                    .status(payment.getStatus())
                    .method(payment.getPaymentMethod())
                    .paymentProviderId(provider.getId()) // can null
                    .orderCode(order != null ? order.getOrderCode() : null)
                    .build();
        }

        BookingTicketResponseDTO data = BookingTicketResponseDTO.builder()
                .tickets(ticketDtos)
                .order(orderDto)
                .payment(payDto)
                .build();

        return ApiResponse.success(data, "Booking created");
    }

    // ===== helpers =====

    private Account resolveAccount(AccountPrincipal principal) {
        if (principal == null) throw new HttpBadRequest("Unauthenticated");
        Integer accountId = principal.getId();
        if (accountId == null) throw new HttpBadRequest("Unauthenticated");
        return accountRepo.findById(accountId)
                .orElseThrow(() -> new HttpBadRequest("Account not found"));
    }

    private String genOrderCode(Integer accountId) {
        return "ORD-" + accountId + "-" + System.currentTimeMillis();
    }

    private void logHistory(Ticket t, TicketStatus oldS, TicketStatus newS, String by, String reason) {
        TicketStatusHistory h = new TicketStatusHistory();
        h.setTicket(t);
        h.setOldStatus(oldS);
        h.setNewStatus(newS);
        h.setChangedBy(by);
        h.setReason(reason);
        ticketStatusHistoryRepo.save(h);
    }
}
