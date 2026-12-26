package com.oosd.shoestore.account;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.salespointframework.useraccount.Role;

import jakarta.validation.Valid;

@Controller
public class AccountController {

	private final AccountService accountService;

	public AccountController(AccountService accountService) {
		this.accountService = accountService;
	}

	@GetMapping("/login")
	public String login() {
		return "account/login";
	}

	@GetMapping("/")
	public String home(Authentication authentication) {
		return authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"))
				? "redirect:/manager"
				: "redirect:/sales";
	}

	@GetMapping("/manager")
	@PreAuthorize("hasAuthority('ROLE_MANAGER')")
	public String managerHome(Authentication authentication, Model model) {
		model.addAttribute("employee", accountService.findByEmployeeCode(authentication.getName()));
		return "account/home";
	}

	@GetMapping("/sales")
	@PreAuthorize("hasAnyAuthority('ROLE_MANAGER', 'ROLE_SALES_STAFF')")
	public String salesHome(Authentication authentication, Model model) {
		model.addAttribute("employee", accountService.findByEmployeeCode(authentication.getName()));
		return "sales/pos";
	}

	@GetMapping("/accounts")
	@PreAuthorize("hasAuthority('ROLE_MANAGER')")
	public String list(Model model) {
		model.addAttribute("accounts", accountService.findAll());
		return "account/list";
	}

	@GetMapping("/accounts/new")
	@PreAuthorize("hasAuthority('ROLE_MANAGER')")
	public String createForm(Model model) {
		AccountForm form = new AccountForm();
		form.setEmployeeCode(accountService.generateNextEmployeeCode());
		model.addAttribute("accountForm", form);
		model.addAttribute("roles", AccountRoles.OPTIONS);
		model.addAttribute("editing", false);
		return "account/form";
	}

	@GetMapping("/accounts/{id}/edit")
	@PreAuthorize("hasAuthority('ROLE_MANAGER')")
	public String editForm(@PathVariable String id, Model model) {
		AccountService.AccountView account = accountService.findById(id);
		AccountForm form = new AccountForm();
		form.setId(account.id());
		form.setEmployeeCode(account.employeeCode());
		form.setFullName(account.fullName());
		form.setPhone(account.phone());
		form.setGender(account.gender());
		form.setAddress(account.address());
		form.setRole(Role.of(account.roleName()));
		model.addAttribute("accountForm", form);
		model.addAttribute("roles", AccountRoles.OPTIONS);
		model.addAttribute("editing", true);
		return "account/form";
	}

	@PostMapping("/accounts/{id}")
	@PreAuthorize("hasAuthority('ROLE_MANAGER')")
	public String update(@PathVariable String id, @Valid @ModelAttribute AccountForm accountForm, BindingResult result,
			Model model, Authentication authentication, RedirectAttributes redirect) {
		if (!AccountRoles.isSupported(accountForm.getRole())) {
			result.rejectValue("role", "role.invalid", "Vui lòng chọn một vai trò hợp lệ.");
		}
		if (accountForm.getPassword() != null && !accountForm.getPassword().isBlank()
				&& (accountForm.getPassword().length() < 8 || accountForm.getPassword().length() > 72)) {
			result.rejectValue("password", "password.invalid", "Mật khẩu mới cần từ 8 đến 72 ký tự.");
		}
		if (result.hasErrors()) {
			model.addAttribute("roles", AccountRoles.OPTIONS);
			model.addAttribute("editing", true);
			return "account/form";
		}
		try {
			AccountService.AccountView existing = accountService.findById(id);
			if (existing.employeeCode().equals(authentication.getName())
					&& !AccountRoles.MANAGER.equals(accountForm.getRole())) {
				throw new IllegalArgumentException("Không thể tự hạ quyền tài khoản đang đăng nhập.");
			}
			accountService.update(id, accountForm.getFullName(), accountForm.getPhone(), accountForm.getGender(),
					accountForm.getAddress(), accountForm.getRole(), accountForm.getPassword());
			redirect.addFlashAttribute("success", "Đã cập nhật tài khoản.");
		} catch (IllegalArgumentException exception) {
			redirect.addFlashAttribute("error", exception.getMessage());
		}
		return "redirect:/accounts";
	}

	@PostMapping("/accounts")
	@PreAuthorize("hasAuthority('ROLE_MANAGER')")
	public String create(@Valid @ModelAttribute AccountForm accountForm, BindingResult result, Model model,
			RedirectAttributes redirect) {
		if (!AccountRoles.isSupported(accountForm.getRole())) {
			result.rejectValue("role", "role.invalid", "Vui lòng chọn một vai trò hợp lệ.");
		}
		if (accountForm.getPassword() == null || accountForm.getPassword().length() < 8
				|| accountForm.getPassword().length() > 72) {
			result.rejectValue("password", "password.invalid", "Mật khẩu cần từ 8 đến 72 ký tự.");
		}
		if (result.hasErrors()) {
			model.addAttribute("roles", AccountRoles.OPTIONS);
			model.addAttribute("editing", false);
			return "account/form";
		}
		try {
			accountService.create(accountForm.getEmployeeCode(), accountForm.getPassword(), accountForm.getFullName(),
					accountForm.getRole(), accountForm.getPhone(), accountForm.getGender(), accountForm.getAddress());
			redirect.addFlashAttribute("success", "Đã tạo tài khoản.");
			return "redirect:/accounts";
		} catch (IllegalArgumentException exception) {
			result.rejectValue("employeeCode", "employeeCode.duplicate", exception.getMessage());
			model.addAttribute("roles", AccountRoles.OPTIONS);
			model.addAttribute("editing", false);
			return "account/form";
		}
	}

	@PostMapping("/accounts/{id}/status")
	@PreAuthorize("hasAuthority('ROLE_MANAGER')")
	public String changeStatus(@PathVariable String id, Authentication authentication, RedirectAttributes redirect) {
		AccountService.AccountView target = accountService.findById(id);
		if (target.employeeCode().equals(authentication.getName())) {
			redirect.addFlashAttribute("error", "Không thể khóa tài khoản đang đăng nhập.");
			return "redirect:/accounts";
		}
		try {
			accountService.setEnabled(id, !target.enabled());
			redirect.addFlashAttribute("success", "Đã cập nhật trạng thái tài khoản.");
		} catch (IllegalArgumentException exception) {
			redirect.addFlashAttribute("error", exception.getMessage());
		}
		return "redirect:/accounts";
	}
}
