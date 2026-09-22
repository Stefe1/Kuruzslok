package hu.bme.aut.android.quacks.ui.screens.GameScreen.Phases.Victory

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import hu.bme.aut.android.quacks.data.database.repository.GameRepository
import hu.bme.aut.android.quacks.data.gamemodel.phases.pulling.LocalGameState

class VictoryScreenViewModel(
    private val repository: GameRepository = GameRepository(),
    private val roomId: String,
) : ViewModel() {

    private val playerId = Firebase.auth.currentUser?.uid ?: throw Exception("No user logged in")

    //init-ben le kell kérdezni mindenkinek a pozícióját és igazából csak nézni hogy ki mikor ready
    //Kell nullázni az embereknek a this.round-os értékét, patkányokat számolni, stb
    //Lehetne az a megoldás, hogy csakis a host tudja elindítani az animációt és tovább lépni stb
    //Ez megkönnyítené, hogy akkor annak a következtére mindenkinek a db állapotát befríssíti majd
}