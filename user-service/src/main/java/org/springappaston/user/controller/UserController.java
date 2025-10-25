package org.springappaston.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springappaston.user.dto.UserDto;
import org.springappaston.user.service.UserService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("user")
@RequiredArgsConstructor
@Tag(name = "User Service")
public class UserController {

    private final UserService userService;

    @PostMapping("createUser")
    @Operation(summary = "Создание пользователя")
    public ResponseEntity<EntityModel<UserDto>> createUser(
            @Valid @RequestBody UserDto userDto) {
        UserDto created = userService.createUser(userDto);
        EntityModel<UserDto> entityModel = EntityModel.of(
                created,
                linkTo(methodOn(UserController.class).getUser(created.getId())).withSelfRel(),
                linkTo(methodOn(UserController.class).updateUser(created.getId(), created)).withRel("update-user"),
                linkTo(methodOn(UserController.class).deleteUser(created.getId())).withRel("delete-user"));
        return ResponseEntity.status(HttpStatus.CREATED).body(entityModel);
    }

    @GetMapping("getUser/{id}")
    @Operation(summary = "Получение пользователя по Id")
    public ResponseEntity<EntityModel<UserDto>> getUser(
            @PathVariable @Parameter(description = "Идентификатор пользователя", required = true) int id) {
        UserDto userDto = userService.getUserById(id);
        EntityModel<UserDto> model = EntityModel.of(
                userDto,
                linkTo(methodOn(UserController.class).getUser(id)).withSelfRel(),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"),
                linkTo(methodOn(UserController.class).updateUser(userDto.getId(), userDto)).withRel("update-user"),
                linkTo(methodOn(UserController.class).deleteUser(id)).withRel("delete-user")
        );
        return ResponseEntity.ok(model);
    }

    @GetMapping("/getAllUsers")
    @Operation(summary = "Получение списка пользователей")
    public ResponseEntity<CollectionModel<EntityModel<UserDto>>> getAllUsers() {
        List<EntityModel<UserDto>> users = userService.getAllUsers().stream()
                .map(userDto -> EntityModel.of(userDto,
                        linkTo(methodOn(UserController.class).getUser(userDto.getId())).withSelfRel(),
                        linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"),
                        linkTo(methodOn(UserController.class).updateUser(userDto.getId(), userDto)).withRel("update-user"),
                        linkTo(methodOn(UserController.class).deleteUser(userDto.getId())).withRel("delete-user")))
                .toList();

        CollectionModel<EntityModel<UserDto>> model = CollectionModel.of(users,
                linkTo(methodOn(UserController.class).getAllUsers()).withSelfRel());

        return ResponseEntity.ok(model);
    }

    @PutMapping("updateUser/{id}")
    @Operation(summary = "Обновление пользователя")
    public ResponseEntity<EntityModel<UserDto>> updateUser(
            @PathVariable @Parameter(description = "Идентификатор пользователя", required = true) int id,
            @Valid @RequestBody UserDto userDto) {
        UserDto updated = userService.updateUser(id, userDto);
        EntityModel<UserDto> model = EntityModel.of(updated,
                linkTo(methodOn(UserController.class).getUser(id)).withSelfRel(),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"),
                linkTo(methodOn(UserController.class).deleteUser(id)).withRel("delete-user")
        );
        return ResponseEntity.ok(model);
    }

    @DeleteMapping("deleteUser/{id}")
    @Operation(summary = "Удаление пользователя")
    public ResponseEntity<Void> deleteUser(
            @PathVariable @Parameter(description = "Идентификатор пользователя", required = true) int id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
