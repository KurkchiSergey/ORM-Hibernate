package ru.netology.datajpa.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.netology.datajpa.entity.Person;
import ru.netology.datajpa.entity.PersonId;
import ru.netology.datajpa.repository.PersonRepository;

import java.util.List;

@RestController
@RequestMapping("/persons")
public class PersonController {

    private final PersonRepository personRepository;

    public PersonController(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    // ---------- CRUD ----------

    // GET /persons — все люди
    @GetMapping
    public List<Person> getAll() {
        return personRepository.findAll();
    }

    // POST /persons — добавить человека (тело запроса — JSON)
    @PostMapping
    public ResponseEntity<Person> create(@RequestBody Person person) {
        if (personRepository.existsById(idOf(person))) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(personRepository.save(person));
    }

    // PUT /persons — изменить телефон и город человека.
    // Человек ищется по первичному ключу: name + surname + age из тела запроса.
    @PutMapping
    public ResponseEntity<Person> update(@RequestBody Person person) {
        if (!personRepository.existsById(idOf(person))) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(personRepository.save(person));
    }

    // DELETE /persons?name=Ivan&surname=Ivanov&age=30 — удалить человека
    @DeleteMapping
    public ResponseEntity<Void> delete(@RequestParam String name,
                                       @RequestParam String surname,
                                       @RequestParam Integer age) {
        PersonId id = new PersonId(name, surname, age);
        if (!personRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        personRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ---------- Методы-запросы ----------

    // GET /persons/by-city?city=Moscow
    @GetMapping("/by-city")
    public List<Person> getByCity(@RequestParam String city) {
        return personRepository.findByCityOfLivingIgnoreCase(city);
    }

    // GET /persons/by-age?age=30 — люди младше 30 лет, по возрастанию возраста
    @GetMapping("/by-age")
    public List<Person> getByAgeLessThan(@RequestParam Integer age) {
        return personRepository.findByAgeLessThanOrderByAgeAsc(age);
    }

    // GET /persons/by-name-and-surname?name=Ivan&surname=Ivanov
    // 200 с найденным человеком или 404, если такого нет
    @GetMapping("/by-name-and-surname")
    public ResponseEntity<Person> getByNameAndSurname(@RequestParam String name,
                                                      @RequestParam String surname) {
        return personRepository.findByNameAndSurname(name, surname)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private PersonId idOf(Person person) {
        return new PersonId(person.getName(), person.getSurname(), person.getAge());
    }
}
