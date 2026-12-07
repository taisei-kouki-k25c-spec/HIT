package com.example.hitandblow;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class PageController {
    private final GameService gameService;
    public PageController(GameService gameService) { this.gameService = gameService; }

    @GetMapping("/")
    public String index() { return "index"; }

    @PostMapping("/create")
    public String create(@RequestParam String name, HttpSession session, Model model) {
        try {
            GameRoom room = gameService.createRoom(cleanName(name));
            GameRoom.Player player = room.players.get(0);
            session.setAttribute("roomId", room.id);
            session.setAttribute("playerId", player.id);
            return "redirect:/room";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "index";
        }
    }

    @PostMapping("/join")
    public String join(@RequestParam String roomId, @RequestParam String name, HttpSession session, Model model) {
        try {
            GameRoom room = gameService.joinRoom(roomId, cleanName(name));
            GameRoom.Player player = room.players.get(room.players.size() - 1);
            session.setAttribute("roomId", room.id);
            session.setAttribute("playerId", player.id);
            return "redirect:/room";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "index";
        }
    }

    @GetMapping("/room")
    public String room(HttpSession session, Model model) {
        try {
            GameRoom room = currentRoom(session);
            GameRoom.Player me = currentPlayer(session, room);
            model.addAttribute("room", room);
            model.addAttribute("me", me);
            model.addAttribute("opponent", room.players.stream().filter(p -> !p.id.equals(me.id)).findFirst().orElse(null));
            return "room";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "index";
        }
    }

    @PostMapping("/secret")
    public String secret(@RequestParam String secret, HttpSession session, Model model) {
        try {
            GameRoom room = currentRoom(session);
            gameService.setSecret(room, currentPlayer(session, room), secret);
            return "redirect:/room";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return room(session, model);
        }
    }

    @PostMapping("/guess")
    public String guess(@RequestParam String guess, HttpSession session, Model model) {
        try {
            GameRoom room = currentRoom(session);
            gameService.guess(room, currentPlayer(session, room), guess);
            return "redirect:/room";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return room(session, model);
        }
    }

    @PostMapping("/refresh")
    public String refresh() { return "redirect:/room"; }

    private GameRoom currentRoom(HttpSession session) {
        Object id = session.getAttribute("roomId");
        if (id == null) throw new IllegalArgumentException("先に部屋を作成するか、部屋に参加してください。");
        return gameService.getRoom(id.toString());
    }
    private GameRoom.Player currentPlayer(HttpSession session, GameRoom room) {
        Object id = session.getAttribute("playerId");
        if (id == null) throw new IllegalArgumentException("プレイヤー情報がありません。");
        return gameService.getPlayer(room, id.toString());
    }
    private String cleanName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("名前を入力してください。");
        return name.trim().substring(0, Math.min(name.trim().length(), 12));
    }
}
