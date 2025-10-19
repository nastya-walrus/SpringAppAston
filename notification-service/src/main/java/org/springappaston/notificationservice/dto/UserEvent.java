package org.springappaston.notificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserEvent {
    public enum Type {CREATED, DELETED}

    private Type type;
    private UserDto user;
    private String traceId;
}
