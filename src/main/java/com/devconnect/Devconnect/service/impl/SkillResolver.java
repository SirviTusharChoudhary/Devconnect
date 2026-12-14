package com.devconnect.Devconnect.service.impl;

import com.devconnect.Devconnect.model.Skill;
import com.devconnect.Devconnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolveSkills(List<String> skillNames) {
        List<Skill> resolvedSkills = new ArrayList<>();
        if (skillNames == null || skillNames.isEmpty()) {
            return resolvedSkills;
        }

        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String rawName : skillNames) {
            if (rawName != null) {
                String trimmed = rawName.trim();
                if (!trimmed.isEmpty()) {
                    uniqueNames.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
                }
            }
        }

        for (String skillName : uniqueNames.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(skillName)
                    .orElseGet(() -> skillRepository.save(new Skill(skillName)));
            resolvedSkills.add(skill);
        }

        return resolvedSkills;
    }
}
