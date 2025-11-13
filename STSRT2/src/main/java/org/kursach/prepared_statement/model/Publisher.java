package org.kursach.prepared_statement.model;

import lombok.Data;
import org.kursach.utils.InputManager;

@Data
public class Publisher {
    private Long id;
    private String name;
    private String city;
    private Integer foundationYear;

    public Publisher() {}

    public Publisher(String name, String city, Integer foundationYear) {
        this.name = name;
        this.city = city;
        this.foundationYear = foundationYear;
    }

    public static Publisher getPublisherFromInput() {
        Publisher publisher = new Publisher();
        System.out.print("Введите название издательства: ");
        publisher.setName(InputManager.getNextLine());
        System.out.print("Введите город (- для пропуска): ");
        publisher.setCity(InputManager.getNextLineWithSkip());
        System.out.print("Введите год основания (1800-2024): ");
        publisher.setFoundationYear(InputManager.getNextIntInRange(1800, 2024));
        return publisher;
    }
}
