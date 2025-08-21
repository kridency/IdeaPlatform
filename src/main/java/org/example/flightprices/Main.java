package org.example.flightprices;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.Collections;
import java.util.stream.Collectors;
import java.util.Comparator;

import java.util.function.Function;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.function.BiPredicate;
import java.util.Optional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;

class TicketDto {
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd.MM.yy");
    private final DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("H:mm");

    @JsonProperty("origin")
    private String origin;
    @JsonProperty("origin_name")
    private String originName;
    @JsonProperty("destination")
    private String destination;
    @JsonProperty("destination_name")
    private String destinationName;
    @JsonProperty("departure_date")
    private String departureDate;
    @JsonProperty("departure_time")
    private String departureTime;
    @JsonProperty("arrival_date")
    private String arrivalDate;
    @JsonProperty("arrival_time")
    private String arrivalTime;
    @JsonProperty("carrier")
    private String carrier;
    @JsonProperty("stops")
    private Integer stops;
    @JsonProperty("price")
    private Integer price;

    public String getOrigin() {
        return origin;
    }

    public String getOriginName() {
        return originName;
    }

    public String getDestination() {
        return destination;
    }

    public String getDestinationName() {
        return destinationName;
    }

    public String getDepartureDate() {
        return departureDate;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public String getArrivalDate() {
        return arrivalDate;
    }

    public String getArrivalTime() {
        return arrivalTime;
    }

    public String getCarrier() {
        return carrier;
    }

    public Integer getStops() {
        return stops;
    }

    public Integer getPrice() {
        return price;
    }

    public Duration getFlightTime() {
        return Duration.between(
            LocalDateTime.of(LocalDate.parse(departureDate, dateFormat), LocalTime.parse(departureTime, timeFormat)), 
            LocalDateTime.of(LocalDate.parse(arrivalDate, dateFormat), LocalTime.parse(arrivalTime, timeFormat))
        );
    }

    public BiPredicate<String, String> doesFit = (s1, s2) -> (getOriginName().equals(s1) || getOriginName().equals(s2)) 
            && (getDestinationName().equals(s1) || getDestinationName().equals(s2));
}

class DataSource {
    private static final String DATA_PATH = "/src/main/resources/tickets.json";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public List<TicketDto> getData() {
        try {
            var data = Files.readString(Paths.get(Paths.get(".").toAbsolutePath().getParent() + DATA_PATH)).replace("\uFEFF", "").trim();
            return objectMapper.readValue(data, new TypeReference<Map<String, List<TicketDto>>>(){}).get("tickets");
        } catch(Exception e) {
            return List.of();
        }
    }
}

public class Main {
    public static void main(String[] args) throws IOException {
        var dataSource = new DataSource();
        var list = dataSource.getData();
        
        list.stream().filter(element -> element.doesFit.test("Владивосток", "Тель-Авив"))
        .collect(Collectors.groupingBy(TicketDto::getCarrier, Collectors.minBy(Comparator.comparing(TicketDto::getFlightTime)))).entrySet().stream()
        .forEach(entry -> System.out.println("Carrier: " + entry.getKey() + "\tFrom: " + entry.getValue().map(TicketDto::getOriginName).orElse("") + "\tTo: " 
            + entry.getValue().map(TicketDto::getDestinationName).orElse("") + "\tDuration: " 
            + entry.getValue().map(TicketDto::getFlightTime).map(value -> 
                String.format("%d hours, %d minutes, %d seconds", value.toHours(), value.toMinutesPart(), value.toSecondsPart())).orElse("0")));

        var average = list.stream().filter(element -> element.doesFit.test("Владивосток", "Тель-Авив"))
        .collect(Collectors.averagingInt(TicketDto::getPrice));
        var sortedList = list.stream().filter(element -> element.doesFit.test("Владивосток", "Тель-Авив"))
        .sorted(Comparator.comparing(TicketDto::getPrice)).toList();
        var index = sortedList.size() / 2;
        
        var median = switch (sortedList.size() % 2) {
        case 0 -> (sortedList.get(index - 1).getPrice() + sortedList.get(index).getPrice()) / 2;
        default -> sortedList.get(index).getPrice();
        };

        System.out.println("Average: " + average + "\tMedian: " + median + "\tDifference: " + (average - median));

    }
}