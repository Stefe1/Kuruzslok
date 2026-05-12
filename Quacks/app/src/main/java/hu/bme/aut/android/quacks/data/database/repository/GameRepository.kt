package hu.bme.aut.android.quacks.data.database.repository

import android.system.Os.close
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import hu.bme.aut.android.quacks.data.database.entity.GameConfig
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlin.jvm.java
import kotlin.random.Random

class GameRepository {
    private val database = Firebase.database.reference

    fun createRoom(hostUid: String, hostName: String, config: GameConfig): String {
        val roomId = generateRandomRoomId() 
        
        val initialRoom = Room(
            hostId = hostUid,
            status = "IN_LOBBY",
            players = mapOf(
                hostUid to PlayerData(name = hostName)
            ),
            gameConfig = config
        )
        
        database.child("rooms").child(roomId).setValue(initialRoom)
        return roomId
    }

    fun joinRoom(roomId: String, playerUid: String, playerName: String) {
        val newPlayer = PlayerData(name = playerName)
        database.child("rooms").child(roomId).child("players").child(playerUid).setValue(newPlayer)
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

    fun updateRoomStatus(roomId: String, newStatus: String) {
        val roomRef = database.child("rooms").child(roomId)
        roomRef.child("status").setValue(newStatus)
    }

}