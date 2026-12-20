package com.oosd.shoestore.account;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Component;

/**
 * Creates the first manager only when explicit environment credentials are
 * provided.
 */
@Component
public class BootstrapManagerInitializer implements CommandLineRunner {

	private final UserAccountManagement accounts;
	private final String employeeCode;
	private final String password;
	private final String fullName;

	public BootstrapManagerInitializer(UserAccountManagement accounts,
			@Value("${app.bootstrap-manager.employee-code:}") String employeeCode,
			@Value("${app.bootstrap-manager.password:}") String password,
			@Value("${app.bootstrap-manager.full-name:Quản lý}") String fullName) {
		this.accounts = accounts;
		this.employeeCode = employeeCode;
		this.password = password;
		this.fullName = fullName;
	}

	@Override
	public void run(String... args) {
		if (employeeCode.isBlank() || password.isBlank() || accounts.findByUsername(employeeCode.trim()).isPresent()) {
			return;
		}
		if (password.length() < 8 || password.length() > 72) {
			throw new IllegalStateException("Bootstrap manager password must contain 8 to 72 characters.");
		}
		UserAccount account = accounts.create(employeeCode.trim(), UnencryptedPassword.of(password),
				AccountRoles.MANAGER);
		String normalizedName = fullName.trim().replaceAll("\\s+", " ");
		int separator = normalizedName.indexOf(' ');
		account.setFirstname(separator < 0 ? normalizedName : normalizedName.substring(0, separator));
		account.setLastname(separator < 0 ? "" : normalizedName.substring(separator + 1));
		accounts.save(account);
	}
}
