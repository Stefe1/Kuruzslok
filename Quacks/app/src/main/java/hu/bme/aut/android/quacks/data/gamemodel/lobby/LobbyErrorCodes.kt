package hu.bme.aut.android.quacks.data.gamemodel.lobby

enum class LobbyErrorCodes(val message: String) {
    NON_EXISTENT_ROOM("Can't find a lobby with that code"),
    LOBBY_CODE_EMPTY("Lobby code cannot be empty"),
    NAME_EMPTY("Name cannot be empty"),
    LOBBY_FULL("Lobby is full"),
    NAME_TAKEN("Name is already taken"),
}