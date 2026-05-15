package com.taopiaopiao.Controller;

import com.taopiaopiao.Entity.MovieSchedule;
import com.taopiaopiao.Entity.UserInfo;
import com.taopiaopiao.Service.CinemaService;
import com.taopiaopiao.Service.MovieService;
import com.taopiaopiao.Service.ScheduleService;
import com.taopiaopiao.Service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    @Autowired
    private MovieService movieService;

    @Autowired
    private CinemaService cinemaService;

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        model.addAttribute("hotMovies", movieService.getHotMovies());
        model.addAttribute("upcomingMovies", movieService.getUpcomingMovies());
        Object userId = session.getAttribute("userId");
        if (userId != null) {
            model.addAttribute("loginUser", userService.getUserById((Long) userId));
        }
        return "home";
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String redirect, Model model) {
        if (redirect != null && !redirect.isEmpty()) {
            model.addAttribute("redirect", redirect);
        } else {
            model.addAttribute("redirect", "/");
        }
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String phone,
                           @RequestParam String code,
                           @RequestParam(required = false) String redirect,
                           HttpSession session,
                           Model model) {
        if (!"1234".equals(code)) {
            model.addAttribute("error", "验证码错误，请重试");
            model.addAttribute("phone", phone);
            if (redirect != null) model.addAttribute("redirect", redirect);
            else model.addAttribute("redirect", "/");
            return "login";
        }
        UserInfo user = userService.findOrCreateUser(phone);
        session.setAttribute("userId", user.getId());
        session.setAttribute("userPhone", user.getPhone());
        session.setAttribute("userNickname", user.getNickname());
        if (redirect != null && !redirect.isEmpty() && !redirect.equals("/login")) {
            return "redirect:" + redirect;
        }
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/movie/{id}")
    public String movieDetail(@PathVariable Long id, Model model, HttpSession session) {
        model.addAttribute("movie", movieService.getMovieById(id));
        List<MovieSchedule> schedules = scheduleService.getSchedulesByMovieId(id);
        Map<String, List<MovieSchedule>> groupedByCinema = schedules.stream()
                .collect(Collectors.groupingBy(MovieSchedule::getCinemaName));
        model.addAttribute("schedulesByCinema", groupedByCinema);
        Object userId = session.getAttribute("userId");
        if (userId != null) {
            model.addAttribute("loginUser", userService.getUserById((Long) userId));
        }
        return "movie_detail";
    }

    @GetMapping("/cinemas")
    public String cinemaList(Model model, HttpSession session) {
        model.addAttribute("cinemas", cinemaService.getAllCinemas());
        Object userId = session.getAttribute("userId");
        if (userId != null) {
            model.addAttribute("loginUser", userService.getUserById((Long) userId));
        }
        return "cinema_list";
    }

    @GetMapping("/search")
    public String search(@RequestParam String keyword, Model model, HttpSession session) {
        model.addAttribute("keyword", keyword);
        model.addAttribute("movies", movieService.searchMovies(keyword));
        model.addAttribute("cinemas", cinemaService.searchCinemas(keyword));
        Object userId = session.getAttribute("userId");
        if (userId != null) {
            model.addAttribute("loginUser", userService.getUserById((Long) userId));
        }
        return "search_result";
    }

    @GetMapping("/cinema/{id}")
    public String cinemaDetail(@PathVariable Long id, Model model, HttpSession session) {
        model.addAttribute("cinema", cinemaService.getCinemaById(id));
        List<MovieSchedule> schedules = scheduleService.getSchedulesByCinemaId(id);
        Map<String, List<MovieSchedule>> groupedByMovie = schedules.stream()
                .collect(Collectors.groupingBy(MovieSchedule::getMovieName));
        model.addAttribute("schedulesByMovie", groupedByMovie);
        Object userId = session.getAttribute("userId");
        if (userId != null) {
            model.addAttribute("loginUser", userService.getUserById((Long) userId));
        }
        return "cinema_detail";
    }
}
