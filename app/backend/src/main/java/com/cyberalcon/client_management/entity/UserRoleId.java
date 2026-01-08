package com.cyberalcon.client_management.entity;

import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode
public class UserRoleId implements Serializable {

    private Long userId;
    private Long roleId;
}
