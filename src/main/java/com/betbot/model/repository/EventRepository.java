package com.betbot.model.repository;

import com.betbot.model.Event;
import com.betbot.model.enums.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {

     List<Event> findAllByCategory(Category category);

}
