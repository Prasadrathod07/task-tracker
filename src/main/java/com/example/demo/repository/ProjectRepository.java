package com.example.demo.repository;

import com.example.demo.entity.Project;
import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface ProjectRepository extends Repository<Project, Integer> {

    Optional<Project> findById(Integer id);
}