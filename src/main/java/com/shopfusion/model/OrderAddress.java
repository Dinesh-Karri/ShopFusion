package com.shopfusion.model;

public class OrderAddress {

    private Long id;
    private Long orderId;
    private String fullName;
    private String phone;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String pincode;
    private String country = "India";
    private String addressType = "HOME";

    public OrderAddress() {
    }

    public static OrderAddress fromUserAddress(UserAddress userAddress, Long orderId) {
        OrderAddress oa = new OrderAddress();
        oa.setOrderId(orderId);
        oa.setFullName(userAddress.getFullName());
        oa.setPhone(userAddress.getPhone());
        oa.setAddressLine1(userAddress.getAddressLine1());
        oa.setAddressLine2(userAddress.getAddressLine2());
        oa.setCity(userAddress.getCity());
        oa.setState(userAddress.getState());
        oa.setPincode(userAddress.getPincode());
        oa.setCountry(userAddress.getCountry() != null ? userAddress.getCountry() : "India");
        oa.setAddressType(userAddress.getAddressType() != null ? userAddress.getAddressType() : "HOME");
        return oa;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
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

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getAddressType() {
        return addressType;
    }

    public void setAddressType(String addressType) {
        this.addressType = addressType;
    }

    public String getFormattedAddress() {
        StringBuilder sb = new StringBuilder();
        if (addressLine1 != null && !addressLine1.isBlank()) {
            sb.append(addressLine1.trim());
        }
        if (addressLine2 != null && !addressLine2.isBlank()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(addressLine2.trim());
        }
        if (city != null && !city.isBlank()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(city.trim());
        }
        if (state != null && !state.isBlank()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(state.trim());
        }
        if (pincode != null && !pincode.isBlank()) {
            if (!sb.isEmpty()) sb.append(" - ");
            sb.append(pincode.trim());
        }
        return sb.toString();
    }
}
