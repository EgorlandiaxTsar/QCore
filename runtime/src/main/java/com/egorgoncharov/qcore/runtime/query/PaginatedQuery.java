package com.egorgoncharov.qcore.runtime.query;

import com.egorgoncharov.qcore.runtime.query.pagination.Pagination;

public interface PaginatedQuery<T extends Pagination> {
    T pagination();
}
