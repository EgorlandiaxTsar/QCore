package com.egorgoncharov.qcore.runtime.requirements;

import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.database.relational.RelationalCrudRepository;

public interface RequiresRelationalCrudRepository<T extends Identifiable<I>, I> {
    RelationalCrudRepository<T, I> repository();
}
