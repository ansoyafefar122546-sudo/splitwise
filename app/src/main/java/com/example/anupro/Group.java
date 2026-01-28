package com.example.anupro;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a group in the Splitwise app
 * Groups can contain multiple expenses
 */
public class Group {
    private String name;
    private String description;
    private List<String> members; // List of friend names in this group

    public Group(String name) {
        this.name = name;
        this.description = "";
        this.members = new ArrayList<>();
    }

    public Group(String name, String description) {
        this.name = name;
        this.description = description;
        this.members = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getMembers() {
        return members;
    }

    public void setMembers(List<String> members) {
        this.members = members;
    }

    public void addMember(String memberName) {
        if (!members.contains(memberName)) {
            members.add(memberName);
        }
    }

    public void removeMember(String memberName) {
        members.remove(memberName);
    }

    public boolean hasMember(String memberName) {
        return members.contains(memberName);
    }
}


