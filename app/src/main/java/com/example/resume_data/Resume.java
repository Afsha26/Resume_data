package com.example.resume_data;

import java.util.List;

public class Resume {
    private String name;
    private List<String> skills;
    private List<Project> projects;

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }

    public List<Project> getProjects() { return projects; }
    public void setProjects(List<Project> projects) { this.projects = projects; }
}