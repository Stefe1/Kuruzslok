package hu.bme.aut.android.quacks.data.database.repository

import android.system.Os.close
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import hu.bme.aut.android.quacks.data.database.entity.PlayerData
import hu.bme.aut.android.quacks.data.database.entity.Room
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.jvm.java
import kotlin.random.Random

class GameRepository {
    private val database = Firebase.database.reference

    fun createRoom(hostUid: String, hostName: String): String {
        val roomId = generateRandomRoomId() 
        
        val initialRoom = Room(
            hostId = hostUid,
            status = "IN_LOBBY",
            players = mapOf(
                hostUid to PlayerData(name = hostName) // A host is egy játékos
            )
        )
        
        database.child("rooms").child(roomId).setValue(initialRoom)
        return roomId
    }

    // 2. Csatlakozás szobához (Ezt hívják a többiek)
    fun joinRoom(roomId: String, playerUid: String, playerName: String) {
        val newPlayer = PlayerData(name = playerName)
        database.child("rooms").child(roomId).child("players").child(playerUid).setValue(newPlayer)
    }

    // 3. A szoba folyamatos figyelése (Ezt használja a ViewModel)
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

    private  fun generateRandomRoomId(): String {
        val charPool: List<Char> = ('a'..'z') + ('A'..'Z') + ('0'..'9')
        return (1..12)
            .map { Random.nextInt(0, charPool.size) }
            .map(charPool::get)
            .joinToString("")
    }

    fun updatePlayerPosition(roomId: String, playerId: String, newPosition: Int) {
        // 1. Rámegyünk a pontos útvonalra a Firebase fában
        val playerRef = database.child("rooms").child(roomId).child("players").child(playerId)

        // 2. Létrehozzuk a "sebészeti" frissítő csomagot
        val updates = mapOf(
            "currentPosition" to newPosition
            // Ha később a Fekete zseton miatt kell a blackChipsInCauldron, azt is ide teheted majd!
        )

        // 3. Csak ezt az egyetlen (vagy pár) mezőt írjuk felül, a többit békén hagyjuk!
        playerRef.updateChildren(updates)
    }

}