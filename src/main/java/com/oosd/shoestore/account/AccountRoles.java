package com.oosd.shoestore.account;

import java.util.List;

import org.salespointframework.useraccount.Role;

public final class AccountRoles {

	public static final Role MANAGER = Role.of("MANAGER");
	public static final Role SALES_STAFF = Role.of("SALES_STAFF");
	public static final List<RoleOption> OPTIONS = List.of(new RoleOption(MANAGER, "Người quản lý"),
			new RoleOption(SALES_STAFF, "Nhân viên bán hàng"));

	private AccountRoles() {
	}

	public static boolean isSupported(Role role) {
		return MANAGER.equals(role) || SALES_STAFF.equals(role);
	}

	public static String displayName(Role role) {
		return OPTIONS.stream().filter(option -> option.value().equals(role)).map(RoleOption::label).findFirst()
				.orElse(role.toString());
	}

	public record RoleOption(Role value, String label) {
	}
}
