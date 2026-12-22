package se.gritacademy.server;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


@JsonIgnoreProperties({"id", "pin"})
public record AdRequest(String subject, String description, Integer price, Seller seller) {
    
}
