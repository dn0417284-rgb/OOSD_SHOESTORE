package com.oosd.shoestore.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


@Entity
@Table(name = "employee_profiles")
public class EmployeeProfile {

	@Id
	@Column(name = "salespoint_account_id", nullable = false, length = 36)
	private String salespointAccountId;

	@Column(length = 30)
	private String phone;

	@Column(length = 20)
	private String gender;

	@Column(length = 255)
	private String address;

	protected EmployeeProfile() {
	}

	public EmployeeProfile(String salespointAccountId, String phone, String gender, String address) {
		this.salespointAccountId = salespointAccountId;
		update(phone, gender, address);
	}

	public String getSalespointAccountId() { return salespointAccountId; }
	public String getPhone() { return phone; }
	public String getGender() { return gender; }
	public String getAddress() { return address; }

	public void update(String phone, String gender, String address) {
		this.phone = normalize(phone);
		this.gender = normalize(gender);
		this.address = normalize(address);
	}

	private String normalize(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}
}
