
package com.telecom.auth_service.config;

import com.telecom.auth_service.entity.Permission;
import com.telecom.auth_service.entity.Role;
import com.telecom.auth_service.repository.PermissionRepository;
import com.telecom.auth_service.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class RoleDataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    @Transactional
    public void run(String... args) {

        // 1. Initialize default roles
        Role userRole = createRoleIfNotExists(
                "ROLE_USER",
                "Default role assigned to registered users"
        );

        Role adminRole = createRoleIfNotExists(
                "ROLE_ADMIN",
                "Administrator role with full customer access"
        );

        // 2. Initialize default permissions
        Permission customerRead = createPermissionIfNotExists(
                "CUSTOMER_READ",
                "Permission to view customer details"
        );

        Permission customerCreate = createPermissionIfNotExists(
                "CUSTOMER_CREATE",
                "Permission to create customers"
        );

        Permission customerUpdate = createPermissionIfNotExists(
                "CUSTOMER_UPDATE",
                "Permission to update customers"
        );

        Permission customerDelete = createPermissionIfNotExists(
                "CUSTOMER_DELETE",
                "Permission to delete customers"
        );

        // 3. Assign permissions to ROLE_USER
        userRole.addPermission(customerRead);

        // 4. Assign permissions to ROLE_ADMIN
        adminRole.addPermission(customerRead);
        adminRole.addPermission(customerCreate);
        adminRole.addPermission(customerUpdate);
        adminRole.addPermission(customerDelete);

        // 5. Persist role-permission associations
        roleRepository.save(userRole);
        roleRepository.save(adminRole);
    }

    private Role createRoleIfNotExists(String name, String description) {

        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name(name)
                                .description(description)
                                .build()
                ));
    }

    private Permission createPermissionIfNotExists(
            String name,
            String description
    ) {

        return permissionRepository.findByName(name)
                .orElseGet(() -> permissionRepository.save(
                        Permission.builder()
                                .name(name)
                                .description(description)
                                .build()
                ));
    }
}
