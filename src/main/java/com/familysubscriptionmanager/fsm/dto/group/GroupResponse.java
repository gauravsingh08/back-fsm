package com.familysubscriptionmanager.fsm.dto.group;

public class GroupResponse {

    private String id;
    private String name;
    private String adminId;

    public GroupResponse() {
    }

    public GroupResponse(String id, String name, String adminId) {
        this.id = id;
        this.name = name;
        this.adminId = adminId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }
}
