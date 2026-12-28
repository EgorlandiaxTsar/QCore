package com.egorgoncharov.qcore.runtime.event;

import com.egorgoncharov.qcore.runtime.EntityReflection;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@EqualsAndHashCode
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventModel<T extends Identifiable<I>, I> {
    private EventType event;
    private List<EntityReflection<T>> targets;
}
