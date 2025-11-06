package com.example.demo.service;

import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Pet;
import com.example.demo.repository.PetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class PetService {
    private final PetRepository repository;

    public PetService(PetRepository repository) {
        this.repository = repository;
    }

    public List<Pet> findAll() {
        return repository.findAll();
    }

    public Pet findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pet não encontrado com id " + id));
    }

    public Pet create(Pet pet) {
        pet.setId(null);
        return repository.save(pet);
    }

    public Pet update(Long id, Pet pet) {
        Pet existing = findById(id);
        existing.setName(pet.getName());
        existing.setSpecies(pet.getSpecies());
        existing.setAge(pet.getAge());
        existing.setVaccinated(pet.getVaccinated());
        existing.setOwnerName(pet.getOwnerName());
        return repository.save(existing);
    }

    public void delete(Long id) {
        Pet existing = findById(id);
        repository.delete(existing);
    }

    @Transactional
    public Pet partialUpdate(Long id, Map<String, Object> updates) {
        Pet existing = findById(id);

        if (updates.containsKey("name")) existing.setName((String) updates.get("name"));
        if (updates.containsKey("species")) existing.setSpecies((String) updates.get("species"));
        if (updates.containsKey("age")) {
            Object v = updates.get("age");
            if (v instanceof Number) existing.setAge(((Number) v).intValue());
            else if (v instanceof String) existing.setAge(Integer.valueOf((String) v));
        }
        if (updates.containsKey("vaccinated")) {
            Object v = updates.get("vaccinated");
            if (v instanceof Boolean) existing.setVaccinated((Boolean) v);
            else if (v instanceof String) existing.setVaccinated(Boolean.valueOf((String) v));
        }
        if (updates.containsKey("ownerName")) existing.setOwnerName((String) updates.get("ownerName"));

        return repository.save(existing);
    }
}

