package org.springappaston.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserEvent {
    public enum Type {CREATED, DELETED}

    private Type type;
    private UserDto user;
    private String traceId = UUID.randomUUID().toString();

    public UserEvent(Type type, UserDto user) {
        this.type = type;
        this.user = user;
    }
}
