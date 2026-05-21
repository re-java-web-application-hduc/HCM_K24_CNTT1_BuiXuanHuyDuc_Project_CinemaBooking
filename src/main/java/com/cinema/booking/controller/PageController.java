package com.cinema.booking.controller;

import com.cinema.booking.dto.ShowtimeRequestDTO;
import com.cinema.booking.dto.UserRegisterDTO;
import com.cinema.booking.entity.Movie;
import com.cinema.booking.entity.User;
import com.cinema.booking.entity.UserProfile;
import com.cinema.booking.repository.*;
import com.cinema.booking.service.BookingService;
import com.cinema.booking.service.MovieService;
import com.cinema.booking.service.ShowtimeService;
import com.cinema.booking.service.StatisticsService;
import com.cinema.booking.service.UserService;
import com.cinema.booking.support.PosterHelper;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class PageController {

    private final MovieService movieService;
    private final ShowtimeService showtimeService;
    private final UserService userService;
    private final BookingService bookingService;
    private final PosterHelper posterHelper;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final RoomRepository roomRepository;
    private final ShowtimeRepository showtimeRepository;
    private final BookingRepository bookingRepository;
    private final StatisticsService statisticsService;

    public PageController(MovieService movieService, ShowtimeService showtimeService, UserService userService,
                          BookingService bookingService, StatisticsService statisticsService,
                          PosterHelper posterHelper, UserRepository userRepository,
                          UserProfileRepository userProfileRepository, RoomRepository roomRepository,
                          ShowtimeRepository showtimeRepository, BookingRepository bookingRepository) {
        this.movieService = movieService;
        this.showtimeService = showtimeService;
        this.userService = userService;
        this.bookingService = bookingService;
        this.statisticsService = statisticsService;
        this.posterHelper = posterHelper;
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.roomRepository = roomRepository;
        this.showtimeRepository = showtimeRepository;
        this.bookingRepository = bookingRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Movie> movies = movieService.getAllMovies();
        model.addAttribute("movies", movies);
        model.addAttribute("posterUrls", movies.stream().collect(Collectors.toMap(
                Movie::getId, m -> posterHelper.resolve(m.getPoster(), m.getTitle()), (a, b) -> a, LinkedHashMap::new)));
        return "index";
    }

    @GetMapping("/movies/{id}")
    public String movieDetail(@PathVariable Long id, Model model) {
        Movie movie = movieService.getMovieById(id);
        model.addAttribute("movie", movie);
        model.addAttribute("posterUrl", posterHelper.resolve(movie.getPoster(), movie.getTitle()));
        model.addAttribute("showtimes", showtimeService.getActiveShowtimesByMovieId(id));
        return "movie-detail";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new UserRegisterDTO());
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute("user") UserRegisterDTO user, BindingResult binding,
                                 @RequestParam String confirmPassword, Model model) {
        if (binding.hasErrors()) return "register";
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Mật khẩu xác nhận không khớp.");
            return "register";
        }
        try {
            userService.register(user);
            return "redirect:/login?registered";
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        User user = currentUser();
        UserProfile profile = userProfileRepository.findByUserUsername(user.getUsername()).orElseGet(() -> {
            UserProfile p = new UserProfile();
            p.setFullName("Chưa cập nhật");
            p.setUser(user);
            return userProfileRepository.save(p);
        });
        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String fullName, @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String email,
                                @RequestParam(required = false) String address, RedirectAttributes ra) {
        UserProfile profile = userProfileRepository.findByUserUsername(currentUser().getUsername())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ."));
        profile.setFullName(fullName);
        profile.setPhone(phone);
        profile.setEmail(email);
        profile.setAddress(address);
        userProfileRepository.save(profile);
        ra.addFlashAttribute("message", "Đã lưu hồ sơ.");
        return "redirect:/profile";
    }

    @GetMapping("/admin")
    public String adminHome() {
        return "admin/dashboard";
    }

    @GetMapping("/admin/movies")
    public String adminMovies(Model model) {
        model.addAttribute("movies", movieService.getAllMovies());
        return "admin/movies";
    }

    @GetMapping("/admin/movies/{id}/edit")
    public String adminEditMovieForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("movie", movieService.getMovieById(id));
            return "admin/movie-edit";
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/movies";
        }
    }

    @PostMapping("/admin/movies")
    public String adminCreateMovie(@RequestParam String title, @RequestParam int duration,
                                   @RequestParam(required = false) String description,
                                   @RequestParam(required = false) String poster, RedirectAttributes ra) {
        try {
            Movie m = new Movie();
            m.setTitle(title);
            m.setDuration(duration);
            m.setDescription(description);
            m.setPoster(poster);
            movieService.createMovie(m);
            ra.addFlashAttribute("message", "Thêm phim thành công.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/movies";
    }

    @PostMapping("/admin/movies/{id}")
    public String adminUpdateMovie(@PathVariable Long id, @RequestParam String title, @RequestParam int duration,
                                   @RequestParam(required = false) String description,
                                   @RequestParam(required = false) String poster, RedirectAttributes ra) {
        try {
            Movie m = new Movie();
            m.setTitle(title);
            m.setDuration(duration);
            m.setDescription(description);
            m.setPoster(poster);
            movieService.updateMovie(id, m);
            ra.addFlashAttribute("message", "Cập nhật phim thành công.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/movies";
    }

    @PostMapping("/admin/movies/{id}/delete")
    public String adminDeleteMovie(@PathVariable Long id, RedirectAttributes ra) {
        try {
            movieService.deleteMovie(id);
            ra.addFlashAttribute("message", "Đã xóa phim.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/movies";
    }

    @GetMapping("/admin/showtimes")
    public String adminShowtimes(Model model) {
        model.addAttribute("movies", movieService.getAllMovies());
        model.addAttribute("rooms", roomRepository.findAll());
        model.addAttribute("showtimes", showtimeRepository.findAllWithMovieAndRoom());
        return "admin/showtimes";
    }

    @PostMapping("/admin/showtimes")
    public String adminCreateShowtime(@RequestParam Long movieId, @RequestParam Long roomId,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                                      RedirectAttributes ra) {
        try {
            ShowtimeRequestDTO dto = new ShowtimeRequestDTO();
            dto.setMovieId(movieId);
            dto.setRoomId(roomId);
            dto.setStartTime(startTime);
            showtimeService.createShowtime(dto);
            ra.addFlashAttribute("message", "Tạo suất chiếu thành công.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/showtimes";
    }

    @GetMapping("/admin/users")
    public String adminUsers(Model model) {
        model.addAttribute("users", userRepository.findAllWithProfile());
        return "admin/users";
    }

    @GetMapping("/admin/revenue")
    public String adminRevenue(Model model) {
        model.addAttribute("reportTitle", "Báo cáo doanh thu");
        model.addAttribute("backUrl", "/admin");
        model.addAttribute("report", bookingRepository.getTopMovieRevenue());
        return "report";
    }

    @GetMapping("/admin/analytics")
    public String adminAnalytics(Model model) {
        model.addAttribute("stats", statisticsService.getAdminDashboardStats());
        return "admin/analytics";
    }

    @GetMapping("/staff")
    public String staffHome() {
        return "staff/dashboard";
    }

    @GetMapping("/staff/showtimes")
    public String staffShowtimes(Model model) {
        model.addAttribute("showtimes", showtimeRepository.findAllWithMovieAndRoom());
        return "staff/showtimes";
    }

    @GetMapping("/staff/revenue")
    public String staffRevenue(Model model) {
        model.addAttribute("reportTitle", "Doanh thu (xem)");
        model.addAttribute("backUrl", "/staff");
        model.addAttribute("report", bookingRepository.getTopMovieRevenue());
        return "report";
    }

    @GetMapping("/staff/orders")
    public String staffOrders(@RequestParam(value = "q", required = false) Long bookingId) {
        if (bookingId != null) {
            return "redirect:/staff/orders/" + bookingId;
        }
        return "staff/orders";
    }

    @GetMapping("/staff/orders/{id}")
    public String staffOrderDetail(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("booking", bookingService.getBookingDetail(id));
            return "staff/order-detail";
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/staff/orders";
        }
    }

    @PostMapping("/staff/orders/{id}/confirm")
    public String staffConfirmPayment(@PathVariable Long id, RedirectAttributes ra) {
        try {
            bookingService.confirmPayment(id);
            ra.addFlashAttribute("message", "Đã xác nhận thanh toán. Đơn chuyển sang SUCCESS.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/staff/orders/" + id;
    }

    @GetMapping("/staff/orders/{id}/print")
    public String staffPrintTicket(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("booking", bookingService.getBookingDetail(id));
            return "staff/ticket-print";
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/staff/orders";
        }
    }

    private User currentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản."));
    }
}
