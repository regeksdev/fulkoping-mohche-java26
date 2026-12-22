package se.gritacademy.server;

public record Ad(long id, String subject, String description, int price, Seller seller) {
}

