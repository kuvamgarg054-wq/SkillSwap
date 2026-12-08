package com.skillswap.model;

import java.util.Objects;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Catalog
 * Author: Priyanshi
 * Description: Master skill entity representing a technology, domain, or subject.
 *              Overrides equals() and hashCode() for Set and Map hashing correctness.
 */
public class Skill {

    private int skillId;
    private String skillName;
    private String category;
    private String description;

    public Skill() {}

    public Skill(int skillId, String skillName, String category, String description) {
        this.skillId = skillId;
        this.skillName = skillName;
        this.category = category;
        this.description = description;
    }

    public int getSkillId() {
        return skillId;
    }

    public void setSkillId(int skillId) {
        this.skillId = skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Skill)) return false;
        Skill other = (Skill) o;
        return skillId == other.skillId || (skillName != null && skillName.equalsIgnoreCase(other.skillName));
    }

    @Override
    public int hashCode() {
        return Objects.hash(skillName != null ? skillName.toLowerCase() : skillId);
    }

    @Override
    public String toString() {
        return String.format("%s [%s]", skillName, category);
    }
}
