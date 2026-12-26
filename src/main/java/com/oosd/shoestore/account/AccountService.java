package com.oosd.shoestore.account;

import java.util.List;
import java.time.Year;
import java.util.ArrayList;

import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AccountService {

	private final UserAccountManagement accounts;
	private final EmployeeProfileRepository profiles;

	public AccountService(UserAccountManagement accounts, EmployeeProfileRepository profiles) {
		this.accounts = accounts;
		this.profiles = profiles;
	}

	@Transactional(readOnly = true)
	public List<AccountView> findAll() {
		return accounts.findAll().stream().map(this::toView).toList();
	}

	@Transactional(readOnly = true)
	public AccountView findById(String id) {
		return accounts.get(UserAccountIdentifier.of(id)).map(this::toView)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
	}

	@Transactional(readOnly = true)
	public AccountView findByEmployeeCode(String employeeCode) {
		return accounts.findByUsername(employeeCode).map(this::toView)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
	}

	@Transactional(readOnly = true)
	public String generateNextEmployeeCode() {
		String prefix = "NV" + Year.now().getValue();
		int prefixLength = prefix.length();

		int maxNumber = accounts.findAll().stream().map(UserAccount::getUsername)
				.filter(code -> code != null && code.startsWith(prefix) && code.matches("^" + prefix + "\\d{4}$"))
				.mapToInt(code -> Integer.parseInt(code.substring(prefixLength))).max().orElse(0);

		return String.format("%s%04d", prefix, maxNumber + 1);
	}

	public AccountView create(String employeeCode, String rawPassword, String fullName, Role role, String phone,
			String gender, String address) {
		if (!AccountRoles.isSupported(role)) {
			throw new IllegalArgumentException("Vai trò tài khoản không hợp lệ.");
		}
		String username = (employeeCode == null || employeeCode.isBlank()) ? generateNextEmployeeCode()
				: employeeCode.trim();
		if (accounts.findByUsername(username).isPresent()) {
			throw new IllegalArgumentException("Mã nhân viên đã được sử dụng.");
		}
		UserAccount account = accounts.create(username, UnencryptedPassword.of(rawPassword), role);
		setName(account, fullName);
		UserAccount saved = accounts.save(account);
		profiles.save(new EmployeeProfile(saved.getId().toString(), phone, gender, address));
		return toView(saved);
	}

	public AccountView update(String id, String fullName, String phone, String gender, String address, Role role,
			String newPassword) {
		if (!AccountRoles.isSupported(role)) {
			throw new IllegalArgumentException("Vai trò tài khoản không hợp lệ.");
		}
		UserAccount account = accounts.get(UserAccountIdentifier.of(id))
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
		Role oldRole = findRole(account);
		if (AccountRoles.MANAGER.equals(oldRole) && !AccountRoles.MANAGER.equals(role) && account.isEnabled()
				&& countEnabledManagers() <= 1) {
			throw new IllegalArgumentException("Không thể hạ quyền quản lý đang hoạt động cuối cùng.");
		}
		account.getRoles().toList().forEach(account::remove);
		account.add(role);
		setName(account, fullName);
		UserAccount saved = accounts.save(account);
		EmployeeProfile profile = profiles.findById(id).orElseGet(() -> new EmployeeProfile(id, null, null, null));
		profile.update(phone, gender, address);
		profiles.save(profile);
		if (newPassword != null && !newPassword.isBlank()) {
			accounts.changePassword(saved, UnencryptedPassword.of(newPassword));
		}
		return toView(saved);
	}

	public void setEnabled(String id, boolean enabled) {
		UserAccount account = accounts.get(UserAccountIdentifier.of(id))
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
		Role role = findRole(account);
		if (!enabled && account.isEnabled() && AccountRoles.MANAGER.equals(role) && countEnabledManagers() <= 1) {
			throw new IllegalArgumentException("Không thể khóa tài khoản quản lý đang hoạt động cuối cùng.");
		}
		account.setEnabled(enabled);
		accounts.save(account);
	}

	private long countEnabledManagers() {
		return accounts.findEnabled().stream().filter(account -> account.hasRole(AccountRoles.MANAGER)).count();
	}

	private Role findRole(UserAccount account) {
		return AccountRoles.OPTIONS.stream().map(AccountRoles.RoleOption::value).filter(account::hasRole).findFirst()
				.orElseThrow(() -> new IllegalStateException("Tài khoản chưa được gán vai trò hợp lệ."));
	}

	private void setName(UserAccount account, String fullName) {
		String normalized = fullName.trim().replaceAll("\\s+", " ");
		int separator = normalized.indexOf(' ');
		account.setFirstname(separator < 0 ? normalized : normalized.substring(0, separator));
		account.setLastname(separator < 0 ? "" : normalized.substring(separator + 1));
	}

	private AccountView toView(UserAccount account) {
		EmployeeProfile profile = profiles.findById(account.getId().toString()).orElse(null);
		return AccountView.from(account, profile);
	}

	public record AccountView(String id, String employeeCode, String fullName, String phone, String gender,
			String address, String roleName, String roleDisplayName, boolean enabled) {
		static AccountView from(UserAccount account, EmployeeProfile profile) {
			List<String> nameParts = new ArrayList<>();
			if (account.getFirstname() != null && !account.getFirstname().isBlank())
				nameParts.add(account.getFirstname());
			if (account.getLastname() != null && !account.getLastname().isBlank())
				nameParts.add(account.getLastname());
			Role accountRole = AccountRoles.OPTIONS.stream().map(AccountRoles.RoleOption::value)
					.filter(account::hasRole).findFirst()
					.orElseThrow(() -> new IllegalStateException("Tài khoản chưa được gán vai trò hợp lệ."));
			return new AccountView(account.getId().toString(), account.getUsername(), String.join(" ", nameParts),
					profile == null ? null : profile.getPhone(), profile == null ? null : profile.getGender(),
					profile == null ? null : profile.getAddress(), accountRole.toString(),
					AccountRoles.displayName(accountRole), account.isEnabled());
		}
	}
}
