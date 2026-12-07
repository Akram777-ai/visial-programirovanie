package kz.atu.lab14;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DisciplineServiceTest {
    @Test void updateChangesSelectedDiscipline() {
        DisciplineService s = new DisciplineService();
        Discipline d = s.getAll().get(0);
        s.updateDiscipline(d.getId(), "Новое название", "NEW101", 4, "2");
        assertEquals("Новое название", s.getAll().get(0).getName());
        assertEquals("NEW101", s.getAll().get(0).getCode());
    }

    @Test void deleteRemovesSelectedDiscipline() {
        DisciplineService s = new DisciplineService();
        int before = s.getAll().size();
        int id = s.getAll().get(0).getId();
        s.deleteDiscipline(id);
        assertEquals(before - 1, s.getAll().size());
    }

    @Test void rejectsDuplicateCode() {
        DisciplineService s = new DisciplineService();
        assertThrows(IllegalArgumentException.class,
                () -> s.addDiscipline("Тест", "DB202", 3, "1"));
    }

    @Test void rejectsCreditsOutsideRange() {
        DisciplineService s = new DisciplineService();
        assertThrows(IllegalArgumentException.class,
                () -> s.addDiscipline("Тест", "TEST1", 11, "1"));
    }

    @Test void rejectsBlankName() {
        DisciplineService s = new DisciplineService();
        assertThrows(IllegalArgumentException.class,
                () -> s.addDiscipline("   ", "TEST2", 3, "1"));
    }

    @Test void searchIgnoresLetterCase() {
        DisciplineService s = new DisciplineService();
        assertFalse(s.search("бАЗЫ").isEmpty());
    }

    @Test void semesterMustBeBetweenOneAndEight() {
        DisciplineService s = new DisciplineService();
        assertThrows(IllegalArgumentException.class,
                () -> s.addDiscipline("Тест", "TEST3", 3, "9"));
    }

    @Test void updateCannotTakeAnotherRecordsCode() {
        DisciplineService s = new DisciplineService();
        Discipline first = s.getAll().get(0);
        assertThrows(IllegalArgumentException.class,
                () -> s.updateDiscipline(first.getId(), "Изменение", "DB202", 4, "2"));
    }
}
