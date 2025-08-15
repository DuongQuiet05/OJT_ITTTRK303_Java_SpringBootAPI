package com.ra.base_spring_boot.model.entity.weeks;

import com.ra.base_spring_boot.model.entity.Bus;
import com.ra.base_spring_boot.model.entity.Station;
import com.ra.base_spring_boot.model.entity.ids.BusStationId;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bus_station")
@Getter
@Setter
@NoArgsConstructor
public class BusStation {

    @EmbeddedId
    private BusStationId id;
    
    
    @ManyToOne(optional = false)
    @MapsId("stationId")
    @JoinColumn(name = "station_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_busstation_station"))
    private Station station;

    @ManyToOne(optional = false)
    @MapsId("busId")
    @JoinColumn(name = "bus_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_busstation_bus"))
    private Bus bus;
}
