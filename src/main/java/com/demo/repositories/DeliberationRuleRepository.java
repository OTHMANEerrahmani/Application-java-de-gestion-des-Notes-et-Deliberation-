package com.demo.repositories;

import com.demo.entities.DeliberationRule;
import java.util.List;
import java.util.Optional;

public interface DeliberationRuleRepository {
    void save(DeliberationRule rule);
    void update(DeliberationRule rule);
    void delete(Long id);
    Optional<DeliberationRule> findById(Long id);
    List<DeliberationRule> findAll();
    Optional<DeliberationRule> findDefaultRule();
}

