package com.ecommerce.aspect;

import com.ecommerce.annotation.RequirePermissions;
import com.ecommerce.common.ResultCode;
import com.ecommerce.context.UserContext;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.service.UmsRoleService;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Aspect
@Component
public class PermissionAspect {

    @Autowired
    private UmsRoleService roleService;

    @Pointcut("@annotation(com.ecommerce.annotation.RequirePermissions)")
    public void permissionPointCut() {
    }

    @Before("permissionPointCut() && @annotation(requirePermissions)")
    public void checkPermission(RequirePermissions requirePermissions) {
        Long adminId = UserContext.getAdminId();
        if (adminId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "未登录或登录已过期");
        }

        String[] requiredPermissions = requirePermissions.value();
        if (requiredPermissions == null || requiredPermissions.length == 0) {
            return;
        }

        Set<String> userPermissions = getUserPermissions(adminId);

        RequirePermissions.LogicalMode logicalMode = requirePermissions.logicalMode();
        if (logicalMode == RequirePermissions.LogicalMode.AND) {
            for (String permission : requiredPermissions) {
                if (!hasPermission(userPermissions, permission)) {
                    throw new BusinessException(ResultCode.FORBIDDEN, "权限不足，缺少权限：" + permission);
                }
            }
        } else {
            boolean hasPermission = false;
            for (String permission : requiredPermissions) {
                if (hasPermission(userPermissions, permission)) {
                    hasPermission = true;
                    break;
                }
            }
            if (!hasPermission) {
                throw new BusinessException(ResultCode.FORBIDDEN, "权限不足");
            }
        }
    }

    private Set<String> getUserPermissions(Long adminId) {
        Set<String> permissions = new HashSet<>();
        List<String> perms = roleService.getPermissions(adminId);
        if (perms != null) {
            permissions.addAll(perms);
        }
        return permissions;
    }

    private boolean hasPermission(Set<String> userPermissions, String requiredPermission) {
        if (userPermissions.contains("*")) {
            return true;
        }
        if (userPermissions.contains(requiredPermission)) {
            return true;
        }
        for (String perm : userPermissions) {
            if (perm.endsWith(":*")) {
                String prefix = perm.substring(0, perm.length() - 2);
                if (requiredPermission.startsWith(prefix + ":")) {
                    return true;
                }
            }
            if (requiredPermission.startsWith(perm + ":")) {
                return true;
            }
        }
        return false;
    }
}
