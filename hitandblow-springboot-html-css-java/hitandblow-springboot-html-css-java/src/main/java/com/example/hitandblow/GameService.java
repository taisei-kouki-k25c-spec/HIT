package com.example.hitandblow;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class GameService {
    private final Map<String, GameRoom> rooms = new ConcurrentHashMap<>();

    public GameRoom createRoom(String name) {
        String roomId = String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
        GameRoom room = new GameRoom(roomId);
        room.players.add(new GameRoom.Player(UUID.randomUUID().toString(), name));
        rooms.put(roomId, room);
        return room;
    }

    public GameRoom joinRoom(String roomId, String name) {
        GameRoom room = rooms.get(roomId);
        if (room == null) throw new IllegalArgumentException("部屋が見つかりません。部屋番号を確認してください。");
        synchronized (room) {
            if (room.players.size() >= 2) throw new IllegalArgumentException("この部屋は満員です。");
            room.players.add(new GameRoom.Player(UUID.randomUUID().toString(), name));
            room.message = "2人そろいました。それぞれ秘密の3桁を設定してください。";
        }
        return room;
    }

    public GameRoom getRoom(String id) {
        GameRoom room = rooms.get(id);
        if (room == null) throw new IllegalArgumentException("部屋が見つかりません。");
        return room;
    }

    public GameRoom.Player getPlayer(GameRoom room, String playerId) {
        return room.players.stream().filter(p -> p.id.equals(playerId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("プレイヤー情報が見つかりません。"));
    }

    public void setSecret(GameRoom room, GameRoom.Player player, String secret) {
        validateNumber(secret);
        synchronized (room) {
            player.secret = secret;
            room.message = "秘密の数字を設定しました。両方のプレイヤーが設定すると予想を開始できます。";
        }
    }

    public void guess(GameRoom room, GameRoom.Player player, String guess) {
        validateNumber(guess);
        synchronized (room) {
            if (room.finished) throw new IllegalArgumentException("このゲームは終了しています。");
            if (room.players.size() != 2 || room.players.stream().anyMatch(p -> p.secret == null))
                throw new IllegalArgumentException("2人が秘密の数字を設定するまで予想できません。");
            GameRoom.Player opponent = room.players.stream().filter(p -> !p.id.equals(player.id)).findFirst().orElseThrow();
            int hit = 0, blow = 0;
            for (int i = 0; i < 3; i++) {
                if (guess.charAt(i) == opponent.secret.charAt(i)) hit++;
                else if (opponent.secret.contains(String.valueOf(guess.charAt(i)))) blow++;
            }
            player.attempts++;
            player.history.add(guess + " ： " + hit + " HIT / " + blow + " BLOW");
            if (hit == 3) {
                room.finished = true;
                room.message = player.name + " さんの正解！ゲーム終了です。";
            } else {
                room.message = player.name + " さんが予想しました。相手の結果は画面を更新して確認してください。";
            }
        }
    }

    private void validateNumber(String number) {
        if (number == null || !number.matches("[0-9]{3}") ||
                number.charAt(0) == number.charAt(1) ||
                number.charAt(0) == number.charAt(2) ||
                number.charAt(1) == number.charAt(2)) {
            throw new IllegalArgumentException("異なる数字3桁で入力してください（例：123）。");
        }
    }
}
