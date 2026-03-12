package com.moviely.moviely.service;

import com.moviely.moviely.domain.Calendar;
import com.moviely.moviely.domain.User;
import com.moviely.moviely.dto.CalendarDto;
import com.moviely.moviely.repository.CalendarRepository;
import com.moviely.moviely.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CalendarService {
    private final CalendarRepository calendarRepository;
    private final UserRepository userRepository;

    @Autowired
    public CalendarService(CalendarRepository calendarRepository, UserRepository userRepository) {
        this.calendarRepository = calendarRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void addEventToCalendar(CalendarDto calendarDto) {
        User user = userRepository.findById(calendarDto.user_id())
                .orElseThrow(() -> new IllegalArgumentException("Invalid user ID"));
        Calendar calendarEvent = Calendar.of(
                user,
                calendarDto.movie_title(),
                calendarDto.movie_content()
        );
        calendarEvent.setWatchDate(calendarDto.watch_date());
        calendarRepository.save(calendarEvent);
    }

    @Transactional
    public void updateEventInCalendar(Long calendarId, CalendarDto calendarDto){
        Calendar calendarEvent = calendarRepository.findById(calendarId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found!"));
        calendarEvent.setMovieTitle(calendarDto.movie_title());
        calendarEvent.setMovieContent(calendarDto.movie_content());
        calendarEvent.setWatchDate(calendarDto.watch_date());
        calendarRepository.save(calendarEvent);
    }

    @Transactional
    public void deleteEventFromCalendar(Long calendarId){
        Calendar calendarEvent = calendarRepository.findById(calendarId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found!"));
        calendarRepository.delete(calendarEvent);
    }

    @Transactional(readOnly = true)
    public List<CalendarDto> getAllCalendarEvents() {
        return calendarRepository.findAll().stream()
                .map(event -> CalendarDto.of(
                        event.getCalendarId(),
                        event.getUser().getId(),
                        event.getMovieTitle(),
                        event.getMovieContent(),
                        event.getWatchDate()
                ))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CalendarDto getCalendarEventById(Long calendarId) {
        Calendar event = calendarRepository.findById(calendarId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found!"));
        return CalendarDto.of(
                event.getCalendarId(),
                event.getUser().getId(),
                event.getMovieTitle(),
                event.getMovieContent(),
                event.getWatchDate()
        );
    }
}