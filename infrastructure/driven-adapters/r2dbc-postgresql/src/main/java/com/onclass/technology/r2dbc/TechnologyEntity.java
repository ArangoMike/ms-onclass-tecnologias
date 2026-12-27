package com.onclass.technology.r2dbc;

import com.onclass.technology.model.technology.Technology;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("technologies")
public record TechnologyEntity(@Id Long id, String name, String description) {

    public static TechnologyEntity from(Technology technology) {
        return new TechnologyEntity(technology.id(), technology.name(), technology.description());
    }

    public Technology toModel() {
        return new Technology(id, name, description);
    }
}
