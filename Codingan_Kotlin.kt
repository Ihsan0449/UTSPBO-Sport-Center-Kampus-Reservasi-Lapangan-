// ===============================
// SPORT CENTER KAMPUS RESERVASI
// ===============================

data class Member(
    val id: String,
    var password: String,
    var nama: String,
    var saldo: Int,
    val bookings: MutableList<Booking> = mutableListOf()
)

data class Resepsionis(
    val id: String,
    var password: String,
    var nama: String
)

data class Lapangan(
    val id: String,
    val nama: String,
    val harga: Int
)

data class Booking(
    val memberId: String,
    val lapangan: String,
    val namaLapangan: String,
    val jadwal: String,
    val harga: Int,
    var status: String
)

// ================= DATABASE =================

val membersDB = mutableMapOf(
    "M01" to Member("M01", "123", "Ihsan", 100000)
)

val resepsionisDB = mutableMapOf(
    "R01" to Resepsionis("R01", "admin123", "Budi")
)

val lapanganList = mapOf(
    "1" to Lapangan("1", "Futsal", 50000),
    "2" to Lapangan("2", "Badminton", 30000),
    "3" to Lapangan("3", "Basket", 60000)
)

val lockedSchedule = mutableListOf<Pair<String, String>>()
val pendingBookings = mutableListOf<Booking>()

// ================= FUNCTIONS =================

fun tampilLapangan() {
    println("\nDaftar Lapangan:")
    lapanganList.forEach { (k, v) ->
        println("$k. ${v.nama} - Rp${v.harga}")
    }
}

fun loginMember() {
    print("ID Member: ")
    val uid = readLine()!!
    print("Password: ")
    val pw = readLine()!!

    val member = membersDB[uid]
    if (member != null && member.password == pw) {
        menuMember(member)
    } else {
        println("Login gagal.")
    }
}

fun menuMember(member: Member) {
    while (true) {
        println("\n=== MENU MEMBER ===")
        println("1. Booking Lapangan")
        println("2. Cek/Top Up Saldo")
        println("3. Lihat Status Booking")
        println("4. Logout")

        when (readLine()) {
            "1" -> booking(member)
            "2" -> menuSaldo(member)
            "3" -> lihatBooking(member)
            "4" -> return
            else -> println("Pilihan tidak valid")
        }
    }
}

fun menuSaldo(member: Member) {
    while (true) {
        println("\n1. Cek Saldo")
        println("2. Top Up")
        println("3. Kembali")

        when (readLine()) {
            "1" -> println("Saldo: ${member.saldo}")
            "2" -> {
                print("Masukkan top up: ")
                val nominal = readLine()?.toIntOrNull()
                if (nominal != null) {
                    member.saldo += nominal
                    println("Top up berhasil.")
                } else {
                    println("Input tidak valid")
                }
            }
            "3" -> return
        }
    }
}

fun booking(member: Member) {
    tampilLapangan()
    print("Pilih lapangan: ")
    val lap = readLine()!!

    if (!lapanganList.containsKey(lap)) {
        println("Lapangan tidak ada")
        return
    }

    print("Pilih jadwal (contoh 19:00): ")
    val jadwal = readLine()!!

    if (lockedSchedule.contains(Pair(lap, jadwal))) {
        println("Jadwal bentrok.")
        return
    }

    for (b in pendingBookings) {
        if (b.lapangan == lap && b.jadwal == jadwal) {
            println("Jadwal bentrok.")
            return
        }
    }

    val harga = lapanganList[lap]!!.harga

    if (member.saldo < harga) {
        println("Saldo tidak cukup.")
        return
    }

    member.saldo -= harga

    val data = Booking(
        member.id,
        lap,
        lapanganList[lap]!!.nama,
        jadwal,
        harga,
        "Pending"
    )

    pendingBookings.add(data)
    member.bookings.add(data)

    println("Booking diajukan.")
}

fun lihatBooking(member: Member) {
    println("\n=== STATUS BOOKING ===")

    if (member.bookings.isEmpty()) {
        println("Belum ada booking.")
        return
    }

    member.bookings.forEach {
        println("${it.namaLapangan} ${it.jadwal} Status: ${it.status}")
    }
}

fun loginResepsionis() {
    print("ID: ")
    val uid = readLine()!!
    print("Password: ")
    val pw = readLine()!!

    val resepsionis = resepsionisDB[uid]
    if (resepsionis != null && resepsionis.password == pw) {
        menuResepsionis()
    } else {
        println("Login gagal")
    }
}

fun menuResepsionis() {
    while (true) {
        println("\n=== MENU RESEPSIONIS ===")
        println("1. Lihat Pending")
        println("2. ACC / Tolak")
        println("3. Kunci Jadwal")
        println("4. Lihat Jadwal Terkunci")
        println("5. Logout")

        when (readLine()) {
            "1" -> lihatPending()
            "2" -> prosesBooking()
            "3" -> kunciJadwal()
            "4" -> println(lockedSchedule)
            "5" -> return
        }
    }
}

fun lihatPending() {
    if (pendingBookings.isEmpty()) {
        println("Tidak ada pending")
        return
    }

    pendingBookings.forEachIndexed { i, b ->
        println("$i ${b.memberId} ${b.namaLapangan} ${b.jadwal} ${b.status}")
    }
}

fun prosesBooking() {
    lihatPending()
    if (pendingBookings.isEmpty()) return

    print("Pilih nomor: ")
    val idx = readLine()?.toIntOrNull() ?: return

    if (idx !in pendingBookings.indices) return

    print("ACC (a) / Tolak (t): ")
    val aksi = readLine()

    val b = pendingBookings[idx]

    if (aksi == "a") {
        b.status = "Di-ACC"
        lockedSchedule.add(Pair(b.lapangan, b.jadwal))
        println("Di-ACC")
    } else if (aksi == "t") {
        b.status = "Ditolak"
        membersDB[b.memberId]?.saldo =
            membersDB[b.memberId]!!.saldo + b.harga
        println("Ditolak")
    }

    pendingBookings.removeAt(idx)
}

fun kunciJadwal() {
    tampilLapangan()
    print("Pilih lapangan: ")
    val lap = readLine()!!
    print("Masukkan jadwal: ")
    val jam = readLine()!!

    val pair = Pair(lap, jam)
    if (!lockedSchedule.contains(pair)) {
        lockedSchedule.add(pair)
        println("Jadwal dikunci.")
    }
}

// ================= MAIN =================

fun main() {
    while (true) {
        println("\n===== LOGIN SYSTEM =====")
        println("1. Login Member")
        println("2. Login Resepsionis")
        println("3. Keluar")

        when (readLine()) {
            "1" -> loginMember()
            "2" -> loginResepsionis()
            "3" -> {
                println("Program selesai")
                return
            }
        }
    }
}