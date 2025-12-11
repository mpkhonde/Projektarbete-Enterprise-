// TodoDto
// Datastruktur för att skicka todo-information
// --------------------------------------------------------

package se.projektarbete.enterprise_projektarbete.todo;

import jakarta.validation.constraints.NotBlank;

public record TodoDto(
        Long id,              // id på todo
        @NotBlank String title, // titel (måste fyllas i)
        String description,     // beskrivning (valfri)
        boolean done            // om todo är klar eller inte
) {}
