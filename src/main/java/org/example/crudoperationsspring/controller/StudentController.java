package org.example.crudoperationsspring.controller;

import org.example.crudoperationsspring.model.Student;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    List<Student> students = new ArrayList<>();

    @GetMapping("/add")
    public String add(
            String name,
            String surname,
            int age,
            @RequestParam(required = false, defaultValue = "отсутствует") String phone,
            String email
    ) {
        if(age < 0 || age > 100) { return "Неккоректный возраст";}

        if(students.stream().anyMatch(x -> x.getEmail().equals(email))) {return "Введенный email уже существует";}

        if(!email.contains("@")) { return "Некорректный формат email"; }
        String[] parts = email.split("@");
        if(parts.length != 2) { return "Некорректный формат email"; }

        boolean result = students.add(new Student(name, surname, age, phone, email));
        if(result) { return "Студент добавлен"; }
        else { return "Ошибка! Студент не добавлен"; }
    }

    @GetMapping("/list")
    public List<Student> getAll() {
        return students;
    }

    @GetMapping("/getId/{id}")
    public String getStudentById(@PathVariable int id){
        Optional<Student> studentOptional = students.stream().
                filter(s -> s.getId() == id).
                findFirst();
        if(studentOptional.isEmpty()) { return "Студента с id " + id + " не существует"; }
        return studentOptional.get().toString();
    }

    @GetMapping("/getNameSurname")
    public String getStudentByNameSurname(
            @RequestParam(name = "name") String name,
            @RequestParam(name = "surname") String surname)
    {
        List<Student> students2 = students.stream().
                filter(s -> name.equals(s.getName()) && surname.equals(s.getSurname()))
                .toList();
        if(students2.isEmpty()) { return "Студента " + name + " " + surname + " не существует"; }

        return students2.toString();
    }

    @GetMapping("/getEmail/{email}")
    public String getStudentByEmail(@PathVariable String email){
        Optional<Student> studentOptional = students.stream().
                filter(s -> email.equals(s.getEmail())).
                findFirst();
        if(studentOptional.isEmpty()) { return "Студента с email " + email + " не существует"; }
        return studentOptional.get().toString();
    }

    @GetMapping("/filterByAge")
    public String getStudentFilterByAge(
            @RequestParam(name = "fromAge") int fromAge,
            @RequestParam(name = "toAge") int toAge
    ) {   List<Student> studentAge = students.stream()
                .filter(s -> s.getAge() >= fromAge && s.getAge() <= toAge)
                .toList();
        if(studentAge.isEmpty()) { return "Студенты, удовлетворяющие условию, отсутствуют"; }
        return studentAge.toString();
    }

    @GetMapping("/update")
    public String updateStudent(
            int id,
            String name,
            String surname,
            int age,
            @RequestParam(required = false, defaultValue = "отсутствует") String phone,
            String email
    ){
        Optional<Student> optionalUpdate = students.stream()
                        .filter(s -> s.getId() == id)
                        .findFirst();
        if (optionalUpdate.isEmpty()) { return "Студента с id " + id + " не существует"; }

        if(age < 0 || age > 100) { return "Неккоректный возраст";}

        if(!email.contains("@")) { return "Некорректный формат email"; }
        String[] parts = email.split("@");
        if(parts.length != 2) { return "Некорректный формат email"; }

        if(students.stream().anyMatch(s -> email.equals(s.getEmail()))) {return "Введенный email уже существует";}

        Student studentUpdate = optionalUpdate.get();
        studentUpdate.setName(name);
        studentUpdate.setSurname(surname);
        studentUpdate.setAge(age);
        studentUpdate.setPhone(phone);
        studentUpdate.setEmail(email);
        return "Данные студента обновлены";
    }

    @GetMapping("/deleteById/{id}")
    public String deleteById(@PathVariable int id) {
       if(students.removeIf(s -> s.getId() == id)) {
           return "Студент с id " + id + " удален";
       } else {
           return "Студента с id " + id + " не существует";
       }
    }

    @GetMapping("/deleteAll")
    public String deleteAll() {
        students.clear();
        return "Все записи удалены";
    }
}
