package kz.atu.lab14;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DisciplineService {
    private final List<Discipline> disciplines = new ArrayList<>();
    private int nextId = 1;

    public DisciplineService() {
        addDiscipline("Основы программирования", "PRG101", 5, "1");
        addDiscipline("Базы данных", "DB202", 5, "2");
        addDiscipline("Визуальное программирование", "VP203", 4, "3");
        addDiscipline("Компьютерные сети", "NET204", 5, "3");
        addDiscipline("Операционные системы", "OS205", 4, "4");
        addDiscipline("Алгоритмы и структуры данных", "ASD206", 5, "2");
        addDiscipline("Информационная безопасность", "IS307", 4, "5");
        addDiscipline("Веб-разработка", "WEB308", 5, "5");
        addDiscipline("Математическая логика", "ML109", 3, "1");
        addDiscipline("Проектирование интерфейсов", "UI310", 4, "6");
    }

    public List<Discipline> getAll() {
        return new ArrayList<>(disciplines);
    }

    public Discipline addDiscipline(String name, String code, int credits, String semester) {
        validate(name, code, credits, semester);
        if (findByCode(code) != null) throw new IllegalArgumentException("Дисциплина с таким кодом уже существует.");
        Discipline item = new Discipline(nextId++, name.trim(), code.trim().toUpperCase(Locale.ROOT), credits, semester.trim());
        disciplines.add(item);
        return item;
    }

    public void updateDiscipline(int id, String name, String code, int credits, String semester) {
        validate(name, code, credits, semester);
        Discipline item = findById(id);
        if (item == null) throw new IllegalArgumentException("Выбранная дисциплина не найдена.");
        Discipline duplicate = findByCode(code);
        if (duplicate != null && duplicate.getId() != id)
            throw new IllegalArgumentException("Другой дисциплине уже назначен такой код.");
        item.setName(name.trim());
        item.setCode(code.trim().toUpperCase(Locale.ROOT));
        item.setCredits(credits);
        item.setSemester(semester.trim());
    }

    public void deleteDiscipline(int id) {
        Discipline item = findById(id);
        if (item == null) throw new IllegalArgumentException("Выбранная дисциплина не найдена.");
        disciplines.remove(item);
    }

    public List<Discipline> search(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return getAll();
        return disciplines.stream().filter(d ->
                d.getName().toLowerCase(Locale.ROOT).contains(q)
                || d.getCode().toLowerCase(Locale.ROOT).contains(q)
                || d.getSemester().toLowerCase(Locale.ROOT).contains(q)).toList();
    }

    private Discipline findById(int id) {
        return disciplines.stream().filter(d -> d.getId() == id).findFirst().orElse(null);
    }

    private Discipline findByCode(String code) {
        String normalized = code.trim().toUpperCase(Locale.ROOT);
        return disciplines.stream().filter(d -> d.getCode().equalsIgnoreCase(normalized)).findFirst().orElse(null);
    }

    private void validate(String name, String code, int credits, String semester) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Введите название дисциплины.");
        if (name.trim().length() < 2) throw new IllegalArgumentException("Название должно содержать минимум 2 символа.");
        if (code == null || !code.trim().matches("[A-Za-zА-Яа-я0-9-]{2,12}"))
            throw new IllegalArgumentException("Код: 2–12 букв, цифр или дефисов.");
        if (credits < 1 || credits > 10) throw new IllegalArgumentException("Количество кредитов должно быть от 1 до 10.");
        if (semester == null || !semester.trim().matches("[1-8]"))
            throw new IllegalArgumentException("Семестр должен быть числом от 1 до 8.");
    }
}
