package io.github.game2d.dungeoncrawler.events;


import io.github.game2d.dungeoncrawler.events.choices.Choice;

import java.util.ArrayList;
import java.util.List;

/**
 * A story encounter shown when the player steps on an event tile: a title, a description and a list of {@link Choice}s.
 */
public class Event {
        String Id;
        String title;
        String description;
        List<Choice> choices = new ArrayList<>();
        public Event(String id, String title, String description, List<Choice> choices) {
            this.Id = id;
            this.title = title;
            this.description = description;
            this.choices = choices;
        }

        public String getId() {
            return Id;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public List<Choice> getChoices() {
            return choices;
        }
    }


