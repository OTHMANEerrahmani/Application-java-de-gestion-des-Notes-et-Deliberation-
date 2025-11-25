package com.demo.repositories.impl;

import com.demo.entities.DeliberationRule;
import com.demo.repositories.DeliberationRuleRepository;
import java.util.*;
import java.util.stream.Collectors;

public class DeliberationRuleRepositoryImpl implements DeliberationRuleRepository {
    private Map<Long, DeliberationRule> storage = new HashMap<>();
    private Long nextId = 1L;
    private Long defaultRuleId = null;

    @Override
    public void save(DeliberationRule rule) {
        if (rule.getId() == null) {
            rule.setId(nextId++);
        }
        storage.put(rule.getId(), rule);

        // La première règle crée devient la règle par défaut
        if (defaultRuleId == null) {
            defaultRuleId = rule.getId();
        }
    }

    @Override
    public void update(DeliberationRule rule) {
        if (rule.getId() == null || !storage.containsKey(rule.getId())) {
            throw new IllegalArgumentException("Règle de délibération non trouvée");
        }
        storage.put(rule.getId(), rule);
    }

    @Override
    public void delete(Long id) {
        if (!storage.containsKey(id)) {
            throw new IllegalArgumentException("Règle de délibération non trouvée");
        }
        storage.remove(id);

        // Si on supprime la règle par défaut, choisir une autre
        if (defaultRuleId != null && defaultRuleId.equals(id)) {
            defaultRuleId = storage.keySet().stream().findFirst().orElse(null);
        }
    }

    @Override
    public Optional<DeliberationRule> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<DeliberationRule> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<DeliberationRule> findDefaultRule() {
        if (defaultRuleId != null) {
            return Optional.ofNullable(storage.get(defaultRuleId));
        }
        return Optional.empty();
    }
}

