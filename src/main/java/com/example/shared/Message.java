package com.example.shared;

import java.io.Serializable;
import java.time.LocalDateTime;

public record Message(
        String sender,
        String content,
        boolean isSecret,
        boolean isMainCharacter,
        LocalDateTime timestamp
) implements Serializable {}