package ru.netology.datajpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.netology.datajpa.entity.Person;
import ru.netology.datajpa.entity.PersonId;

import java.util.List;
import java.util.Optional;

/**
 * JpaRepository<Person, PersonId> уже содержит основные CRUD-методы:
 * save, findById, findAll, existsById, deleteById, count и другие.
 * <p>
 * Методы ниже — методы-запросы: Spring Data строит запрос по имени метода,
 * писать SQL или JPQL не нужно.
 */
@Repository
public interface PersonRepository extends JpaRepository<Person, PersonId> {

    // Найти всех людей, живущих в указанном городе (без учёта регистра)
    List<Person> findByCityOfLivingIgnoreCase(String city);

    // Найти всех людей младше указанного возраста
    List<Person> findByAgeLessThanOrderByAgeAsc(Integer age);


    // Optional: человека с таким именем и фамилией может не быть
    Optional<Person> findByNameAndSurname(String name, String surname);
}
