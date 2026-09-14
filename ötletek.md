Ahhoz, hogy megcsináljam a backendet, vhogy úgy kellene, hogy a zsák az fent legyen majd a db-ben. Talán a szabály rendszernek is fent kéne, hogy legyen és akkor nem kell mindig meghatározni.



A java-s megoldás-tól annyiban különböző, hogy kb minden ami benne van a roundContex-tben az megvan a CauldronScreen handlerjében.





A lobby-ba úgy kell majd becsatlakozni, hogy mező1: **lobby** kód, mező2: **név,** a db-ben meg úgy lesznek elmentve, hogy player\_uuid és akkor amikor meg kell jeleníteni, akkor parse-olom úgy, hogy leveszem a uuid-t róla.



Amikor van olyan, mint itt a lobby-nál, hogy átmenet két képernyő között, de ténylegesen át kell vinni az adatokat, akkor ugye a gomb-nál úgy kell majd, hogy {viewmodel.closingFunc(); <paraméterként kapott képernyő cserés függvény>}



Össze kéne vonni a jelenlegi egy körhöz tartozó screeneket. Lenne egy központi ami a gamescreen lenne. Itt azt jelenítené meg, ami éppen a fázisnak megfelelő. Így meg lenne oldva, hogy egy nagy közös viewmodellje lenne az egésznek, de a megjelenítés az külön külön lenne

