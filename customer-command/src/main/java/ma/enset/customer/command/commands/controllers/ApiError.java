package ma.enset.customer.command.commands.controllers;

import java.time.Instant;

public record ApiError(String code, String message, Instant timestamp) {
}
