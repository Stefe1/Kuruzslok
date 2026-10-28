package hu.bme.aut.android.quacks.data.database.repository

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.GenericTypeIndicator
import com.google.firebase.database.MutableData
import com.google.firebase.database.ServerValue
import com.google.firebase.database.Transaction
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.IngredientEntity
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlin.jvm.java
import kotlin.random.Random
import hu.bme.aut.android.quacks.data.database.entity.FieldEntity

class GameRepository {
    private val database = Firebase.database.reference

    fun createRoom(hostUid: String, hostName: String, config: GameConfig, playerColour: String): String {
        val roomId = generateRandomRoomId() 
        
        val initialRoom = Room(
            hostId = hostUid,
            status = "IN_LOBBY",
            players = mapOf(
                hostUid to PlayerData(name = hostName, colour = playerColour, masterBag = listOf(
                    IngredientEntity("Mushroom", 1),
                    IngredientEntity("Pumpkin", 1),
                    IngredientEntity("White", 1),
                    IngredientEntity("White", 1),
                    IngredientEntity("White", 1),
                    IngredientEntity("White", 1),
                    IngredientEntity("White", 2),
                    IngredientEntity("White", 2),
                    IngredientEntity("White", 3),
                    IngredientEntity("Ghost", 1),
                    IngredientEntity("Ghost", 1),
                    IngredientEntity("Ghost", 1),
                    IngredientEntity("Ghost", 1),
                    IngredientEntity("Ghost", 1),
                    IngredientEntity("Ghost", 1),
                ))
            ),
            gameConfig = config
        )
        
        database.child("rooms").child(roomId).setValue(initialRoom)
        return roomId
    }

    fun joinRoom(roomId: String, playerUid: String, playerName: String, playerColour: String) {
        val newPlayer = PlayerData(name = playerName, colour = playerColour, masterBag =
            listOf(
                IngredientEntity("Mushroom", 1),
                IngredientEntity("Pumpkin", 1),
                IngredientEntity("White", 1),
                IngredientEntity("White", 1),
                IngredientEntity("White", 1),
                IngredientEntity("White", 1),
                IngredientEntity("White", 2),
                IngredientEntity("White", 2),
                IngredientEntity("White", 3),
            ))
        database.child("rooms").child(roomId).child("players").child(playerUid).setValue(newPlayer)
    }

    fun leaveRoom(roomId: String, playerUid: String) {
        database.child("rooms").child(roomId).child("players").child(playerUid).removeValue()
    }


    fun addRubies(roomId: String, playerId: String, amountToAdd: Int) {
        val playerRef = database.child("rooms").child(roomId).child("players").child(playerId)

        // A ServerValue.increment garantálja, hogy sosem írják felül egymást a pókok!
        val updates = mapOf(
            "rubies" to ServerValue.increment(amountToAdd.toLong())
        )

        playerRef.updateChildren(updates)
    }

    fun addStartingPosition(roomId: String, playerId: String, amountToAdd: Int) {
        val playerRef = database.child("rooms").child(roomId).child("players").child(playerId)
        val updates = mapOf(
            "startingPosition" to ServerValue.increment(amountToAdd.toLong())
        )
        playerRef.updateChildren(updates)
    }

    fun increaseRoundCount(roomId: String, playerId: String, value: Int) {
        val roomRef = database.child("rooms").child(roomId)

        val updates = mapOf(
            "round" to value
        )

        roomRef.updateChildren(updates)
    }

    fun observeRoom(roomId: String): Flow<Room?> = callbackFlow {
        val ref = database.child("rooms").child(roomId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val room = snapshot.getValue(Room::class.java)
                trySend(room) // Küldjük az új adatot a Flow-ba
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    suspend fun getRoomOnce(roomId: String): Room? {
        return try {
            val snapshot = database.child("rooms").child(roomId).get().await()
            snapshot.getValue(Room::class.java)
        } catch (e: Exception) {
            null
        }
    }

    private  fun generateRandomRoomId(): String {
        val charPool: List<Char> = ('a'..'z')  + ('0'..'9')
        return (1..4)
            .map { Random.nextInt(0, charPool.size) }
            .map(charPool::get)
            .joinToString("")
    }

    fun updatePlayerPosition(roomId: String, playerId: String, newPosition: Int) {
        val playerRef = database.child("rooms").child(roomId).child("players").child(playerId)

        val updates = mapOf(
            "currentPosition" to newPosition
        )

        playerRef.updateChildren(updates)
    }
    fun updatePlayerStatus(roomId: String, playerId: String, isReady: Boolean) {
        val playerRef = database.child("rooms").child(roomId).child("players").child(playerId)
        val updates = mapOf(
            "ready" to isReady
        )

        playerRef.updateChildren(updates)
    }

    fun updatePlayerVictoryPointsThisRound(roomId: String, playerId: String, victoryPoints: Int) {
        val playerRef = database.child("rooms").child(roomId).child("players").child(playerId)
        val updates = mapOf(
            "victoryPointsThisRound" to victoryPoints
        )

        playerRef.updateChildren(updates)
    }

    fun addVictoryPointsThisRound(roomId: String, playerId: String, victoryPoints: Int) {
        val playerRef = database.child("rooms").child(roomId).child("players").child(playerId)
        val updates = mapOf(
            "victoryPointsThisRound" to  ServerValue.increment(victoryPoints.toLong())
        )

        playerRef.updateChildren(updates)
    }

    fun addVictoryPoints(roomId: String, playerId: String, amountToAdd: Int) {
        val playerRef = database.child("rooms").child(roomId).child("players").child(playerId)
        val updates = mapOf(
            "victoryPointsTotal" to ServerValue.increment(amountToAdd.toLong())
        )
        playerRef.updateChildren(updates)
    }

    fun updatePlayerRatBonuses(roomId: String, playerId: String, totalBonusPoints: Int) {
        val playerRef = database.child("rooms").child(roomId).child("players").child(playerId)
        val updates = mapOf(
            "ratBonus" to totalBonusPoints
        )

        playerRef.updateChildren(updates)
    }

    fun updatePlayerFlask(roomId: String, playerId: String, hasFlask: Boolean) {
        val playerRef = database.child("rooms").child(roomId).child("players").child(playerId)
        val updates = mapOf(
            "hasFlask" to hasFlask
        )

        playerRef.updateChildren(updates)
    }

    fun updatePlayerEvalRoute(roomId: String, playerId: String, evalRoute: String) {
        val playerRef = database.child("rooms").child(roomId).child("players").child(playerId)
        val updates = mapOf(
            "evalRoute" to evalRoute
        )

        playerRef.updateChildren(updates)
    }

    fun updateBlackChips(roomId: String, playerId: String, count: Int) {
        val playerRef = database.child("rooms").child(roomId).child("players").child(playerId)
        val updates = mapOf(
            "blackChips" to count
        )
        playerRef.updateChildren(updates)
    }

    fun updateRoomStatus(roomId: String, newStatus: String) {
        val roomRef = database.child("rooms").child(roomId)
        roomRef.child("status").setValue(newStatus)
    }

    fun addIngredientToMasterBag(roomId: String, playerId: String, newIngredient: IngredientEntity) {
        // Pontosan a játékos zsákjára mutatunk
        val bagRef = database.child("rooms").child(roomId).child("players").child(playerId).child("masterBag")

        // Firebase Tranzakció indítása
        bagRef.runTransaction(object : Transaction.Handler {
            override fun doTransaction(mutableData: MutableData): Transaction.Result {
                val typeIndicator = object : GenericTypeIndicator<MutableList<IngredientEntity>>() {}
                val currentBag = mutableData.getValue(typeIndicator) ?: mutableListOf()

                currentBag.add(newIngredient)

                mutableData.value = currentBag
                return Transaction.success(mutableData)
            }

            override fun onComplete(error: DatabaseError?, committed: Boolean, currentData: DataSnapshot?) {
                if (error != null) {
                    println("Error while purchasing ingredient: ${error.message}")
                }
            }
        })
    }

    fun updatePlayerCauldron(roomId: String, playerId: String, occupiedFields: List<FieldEntity>) {
        val cauldronRef = database.child("rooms").child(roomId).child("players").child(playerId).child("cauldron")

        cauldronRef.runTransaction(object : Transaction.Handler {
            override fun doTransaction(mutableData: MutableData): Transaction.Result {
                mutableData.value = occupiedFields
                return Transaction.success(mutableData)
            }

            override fun onComplete(error: DatabaseError?, committed: Boolean, currentData: DataSnapshot?) {
                if (error != null) {
                    println("Error while purchasing ingredient: ${error.message}")
                }
            }
        })

    }

    fun removeIngredientFromMasterBag(roomId: String, playerId: String, removeable: IngredientEntity) {
        val bagRef = database.child("rooms").child(roomId).child("players").child(playerId).child("masterBag")

        bagRef.runTransaction(object : Transaction.Handler {
            override fun doTransaction(mutableData: MutableData): Transaction.Result {
                val typeIndicator = object : GenericTypeIndicator<MutableList<IngredientEntity>>() {}
                val currentBag = mutableData.getValue(typeIndicator) ?: mutableListOf()

                currentBag.remove(removeable)

                mutableData.value = currentBag
                return Transaction.success(mutableData)
            }

            override fun onComplete(error: DatabaseError?, committed: Boolean, currentData: DataSnapshot?) {
                if (error != null) {
                    println("Error while purchasing ingredient: ${error.message}")
                }
            }
        })
    }

    fun removePlayerOrDeleteRoom(roomId: String, playerId: String, onComplete: () -> Unit = {}) {
        val roomRef = database.child("rooms").child(roomId)

        roomRef.runTransaction(object : Transaction.Handler {
            override fun doTransaction(mutableData: MutableData): Transaction.Result {
                val room = mutableData.getValue(Room::class.java)

                if (room != null) {
                    val players = room.players.toMutableMap()

                    players.remove(playerId)

                    if (players.isEmpty()) {
                        mutableData.value = null
                    } else {
                        var updatedRoom = room.copy(players = players)

                        if (room.hostId == playerId) {
                            val newHostId = players.keys.firstOrNull()
                            if (newHostId != null) {
                                updatedRoom = updatedRoom.copy(hostId = newHostId)
                            }
                        }

                        mutableData.value = updatedRoom
                    }
                }

                return Transaction.success(mutableData)
            }

            override fun onComplete(
                error: DatabaseError?,
                committed: Boolean,
                currentData: DataSnapshot?
            ) {
                if (error != null) {
                    println("Error while leaving room: ${error.message}")
                }
                onComplete()
            }
        })
    }

}