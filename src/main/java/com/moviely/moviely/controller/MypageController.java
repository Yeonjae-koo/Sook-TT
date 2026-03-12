package com.moviely.moviely.controller;

import com.moviely.moviely.dto.CalendarDto;
import com.moviely.moviely.dto.WatchedListDto;
import com.moviely.moviely.dto.WishListDto;
import com.moviely.moviely.service.CalendarService;
import com.moviely.moviely.service.WatchedListService;
import com.moviely.moviely.service.WishListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequestMapping("/mypage")
@Controller
public class MypageController {
    private final WatchedListService watchedListService;
    private final WishListService wishListService;
    private final CalendarService calendarService;

    @Autowired
    public MypageController(WatchedListService watchedListService, WishListService wishListService, CalendarService calendarService) {
        this.watchedListService = watchedListService;
        this.wishListService = wishListService;
        this.calendarService = calendarService;
    }

    @GetMapping
    public String mypage(ModelMap map) {
        map.addAttribute("mypage", List.of());
        return "/mypage";
    }

    @PostMapping("/watchedList")
    @ResponseBody
    public ResponseEntity<Map<String, String>> addWatchedList(@RequestBody WatchedListDto watchedListDto) {
        try {
            watchedListService.addMovieToWatched(watchedListDto);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Watched movies added successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/wishList")
    @ResponseBody
    public ResponseEntity<Map<String, String>> addWishList(@RequestBody WishListDto wishListDto) {
        try {
            wishListService.addMovieToWish(wishListDto);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Wish movies added successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/watchedList")
    @ResponseBody
    public ResponseEntity<List<WatchedListDto>> getWatchedList(@RequestParam Long userId) {
        List<WatchedListDto> watchedList = watchedListService.getWatchedMovies(userId);
        return ResponseEntity.ok(watchedList);
    }

    @GetMapping("/wishList")
    @ResponseBody
    public ResponseEntity<List<WishListDto>> getWishList(@RequestParam Long userId) {
        List<WishListDto> wishList = wishListService.getWishMovies(userId);
        return ResponseEntity.ok(wishList);
    }

    @PostMapping("/calendar")
    @ResponseBody
    public ResponseEntity<Map<String, String>> addCalendarEvent(@RequestBody CalendarDto calendarDto){
        try{
            calendarService.addEventToCalendar(calendarDto);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Event added to calendar successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e){
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/calendar")
    @ResponseBody
    public ResponseEntity<List<CalendarDto>> getAllCalendarEvents() {
        try {
            List<CalendarDto> calendarEvents = calendarService.getAllCalendarEvents();
            return ResponseEntity.ok(calendarEvents);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    /*
    @GetMapping("/calendar/{calendar_id}")
    @ResponseBody
    public ResponseEntity<CalendarDto> getCalendarEventById(@PathVariable Long calendar_id) {
        try {
            CalendarDto calendarEvent = calendarService.getCalendarEventById(calendar_id);
            return ResponseEntity.ok(calendarEvent);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }*/

    @GetMapping("/calendar/{calendar_id}")
    @ResponseBody
    public ResponseEntity<CalendarDto> getCalendarEventById(@PathVariable Long calendar_id) {
        try {
            CalendarDto calendarEvent = calendarService.getCalendarEventById(calendar_id);
            return ResponseEntity.ok(calendarEvent);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PutMapping("/calendar/{calendar_id}")
    @ResponseBody
    public ResponseEntity<Map<String, String>> updateCalendarEvent(@PathVariable Long calendar_id, @RequestBody CalendarDto calendarDto){
        try{
            calendarService.updateEventInCalendar(calendar_id, calendarDto);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Event updated successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e){
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/calendar/{calendar_id}")
    @ResponseBody
    public ResponseEntity<Map<String, String>> deleteCalendarEvent(@PathVariable Long calendar_id) {
        try {
            calendarService.deleteEventFromCalendar(calendar_id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Event deleted successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}