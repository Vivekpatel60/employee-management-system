export const ROLE_LABELS = {
    ROLE_SUPERUSER: 'Superuser',
    ROLE_ADMIN: 'Admin',
    ROLE_EMPLOYEE: 'Employee',
};

export function primaryRole(user) {
    return user?.roles?.includes('ROLE_SUPERUSER')
        ? 'ROLE_SUPERUSER'
        : user?.roles?.includes('ROLE_ADMIN')
            ? 'ROLE_ADMIN'
            : 'ROLE_EMPLOYEE';
}
