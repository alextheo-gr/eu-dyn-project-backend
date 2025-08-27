package dev.alextheo.eu_dyn_project.dto;

import dev.alextheo.eu_dyn_project.AddressType;

/**
 * Data transfer object for partial updates (PATCH) of Address entities.
 */
public class AddressPatchDTO {
    private Long id;

    private AddressType type;

    private String address;

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public AddressType getType() { return type; }

    public void setType(AddressType type) { this.type = type; }

    public String getAddress() { return address; }

    public void setAddress(String address) { this.address = address; }
}
