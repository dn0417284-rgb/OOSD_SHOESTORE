package com.oosd.shoestore.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.salespointframework.useraccount.Role;

public class AccountForm {

	@NotBlank(message = "Vui lòng nhập mã nhân viên.")
	@Size(max = 50, message = "Mã nhân viên tối đa 50 ký tự.")
	private String employeeCode;

	private String id;

	@Size(max = 72, message = "Mật khẩu tối đa 72 ký tự.")
	private String password;

	@NotBlank(message = "Vui lòng nhập họ tên.")
	@Size(max = 120)
	private String fullName;

	@Size(max = 30)
	private String phone;

	@Size(max = 20)
	private String gender;

	@Size(max = 255)
	private String address;

	@NotNull(message = "Vui lòng chọn vai trò.")
	private Role role;

	public String getEmployeeCode() {
		return employeeCode;
	}

	public void setEmployeeCode(String employeeCode) {
		this.employeeCode = employeeCode;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}
}
