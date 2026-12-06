package service;

import model.Library;
import model.LibraryProblem;
import utils.StatusRules;

import java.util.ArrayList;
import java.util.List;

public class LibraryValidator {
    private final Library library;

    public LibraryValidator(Library library) {
        this.library = library;
    }

    public List<LibraryProblem> validate() {
        List<LibraryProblem> result = new ArrayList<>();

        //id книги встречается несколько раз
        // у читателя есть книга, отсутствующая в каталоге
        result.addAll(new TwoRulesTask().findProblems(library));

        //книга находится у читателя, но помечена доступной
        //книга недоступна, но ни у одного читателя ее нет
        result.addAll(StatusRules.find(library.getAllBooks(), library.getAllReaders()));

        result.sort(ReportOrder.byBookAndType());

        return result;
    }
}
