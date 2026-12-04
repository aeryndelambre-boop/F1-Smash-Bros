package com.basespringboot.service;

import org.springframework.stereotype.Service;
import com.basespringboot.repository.CharacterRepository;

import lombok.AllArgsConstructor;

import com.basespringboot.entity.CharacterEntity;
import com.basespringboot.dto.CharacterRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@AllArgsConstructor 
public class CharacterService {

    private final CharacterRepository characterRepository;

    public CharacterEntity add(CharacterRequest dto) {
        CharacterEntity character = new CharacterEntity();
        character.setCategory(dto.getCategory());
        character.setName(dto.getName());
        character.setLicenceTeam(dto.getLicenceTeam());
        character.setAge(dto.getAge());
        character.setDescription(dto.getDescription());

        return characterRepository.save(character);
    }

    public List<CharacterEntity> getAllCharacters() {
        return characterRepository.findAll();
    }

    public CharacterEntity getCharacter(Integer id) {
        return characterRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Character not found: " + id));
    }

    public CharacterEntity update(String name, CharacterRequest dto) {
        CharacterEntity character = characterRepository.findAll().stream()
            .filter(existing -> existing.getName().equals(name))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Character not found"));

        character.setCategory(dto.getCategory());
        character.setName(dto.getName());
        character.setLicenceTeam(dto.getLicenceTeam());
        character.setAge(dto.getAge());
        character.setDescription(dto.getDescription());

        return characterRepository.save(character);
    }

    public void delete(String name) {
        CharacterEntity character = characterRepository.findAll().stream()
            .filter(existing -> existing.getName().equals(name))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Character not found"));

        characterRepository.delete(character);
    }
}