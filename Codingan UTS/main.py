
# ===============================
# SPORT CENTER KAMPUS RESERVASI
# ===============================

members_db = {
    "M01": {
        "password": "123",
        "nama": "Ihsan",
        "saldo": 100000,
        "bookings": []
    }
}

resepsionis_db = {
    "R01": {
        "password": "admin123",
        "nama": "Budi"
    }
}

lapangan_list = {
    "1": {"nama": "Futsal", "harga": 50000},
    "2": {"nama": "Badminton", "harga": 30000},
    "3": {"nama": "Basket", "harga": 60000}
}

# dikunci resepsionis (langsung tidak bisa dibooking)
locked_schedule = []

# booking menunggu ACC
pending_bookings = []


def tampil_lapangan():
    print("\nDaftar Lapangan:")
    for k, v in lapangan_list.items():
        print(f"{k}. {v['nama']} - Rp{v['harga']}")


def login_member():
    uid = input("ID Member: ")
    pw = input("Password: ")

    if uid in members_db and members_db[uid]["password"] == pw:
        menu_member(uid)
    else:
        print("Login gagal.")


def menu_member(uid):
    while True:
        print("\n=== MENU MEMBER ===")
        print("1. Booking Lapangan")
        print("2. Cek/Top Up Saldo")
        print("3. Lihat Status Booking")
        print("4. Logout")

        pilih = input("Pilih: ")

        if pilih == "1":
            booking(uid)
        elif pilih == "2":
            menu_saldo(uid)
        elif pilih == "3":
            lihat_booking(uid)
        elif pilih == "4":
            break
        else:
            print("Pilihan tidak valid")


def menu_saldo(uid):
    while True:
        print("\n1. Cek Saldo")
        print("2. Top Up")
        print("3. Kembali")
        p = input("Pilih: ")

        if p == "1":
            print("Saldo:", members_db[uid]["saldo"])
        elif p == "2":
            nominal = int(input("Masukkan top up: "))
            members_db[uid]["saldo"] += nominal
            print("Top up berhasil.")
        elif p == "3":
            break


def booking(uid):
    tampil_lapangan()
    lap = input("Pilih lapangan: ")

    if lap not in lapangan_list:
        print("Lapangan tidak ada")
        return

    jadwal = input("Pilih jadwal (contoh 19:00): ")

    # jika dikunci resepsionis
    if (lap, jadwal) in locked_schedule:
        print("Jadwal bentrok. Sudah disewa / dikunci.")
        return

    # jika ada pending booking lain di slot sama
    for b in pending_bookings:
        if b["lapangan"] == lap and b["jadwal"] == jadwal:
            print("Jadwal bentrok. Sedang diajukan user lain.")
            return

    harga = lapangan_list[lap]["harga"]

    if members_db[uid]["saldo"] < harga:
        print("Saldo tidak cukup.")
        return

    # saldo dipotong saat ajukan booking
    members_db[uid]["saldo"] -= harga

    data = {
        "member_id": uid,
        "lapangan": lap,
        "nama_lapangan": lapangan_list[lap]["nama"],
        "jadwal": jadwal,
        "harga": harga,
        "status": "Pending"
    }

    pending_bookings.append(data)
    members_db[uid]["bookings"].append(data)

    print("Booking diajukan. Menunggu ACC resepsionis.")


def lihat_booking(uid):
    print("\n=== STATUS BOOKING ===")
    data = members_db[uid]["bookings"]

    if not data:
        print("Belum ada booking.")
        return

    for i in data:
        print(
            i["nama_lapangan"],
            i["jadwal"],
            "Status:",
            i["status"]
        )


def login_resepsionis():
    uid = input("ID Resepsionis: ")
    pw = input("Password: ")

    if uid in resepsionis_db and resepsionis_db[uid]["password"] == pw:
        menu_resepsionis()
    else:
        print("Login gagal")


def menu_resepsionis():
    while True:
        print("\n=== MENU RESEPSIONIS ===")
        print("1. Lihat Booking Pending")
        print("2. ACC / Tolak Booking")
        print("3. Kunci Jadwal")
        print("4. Lihat Jadwal Terkunci")
        print("5. Logout")

        p = input("Pilih: ")

        if p == "1":
            lihat_pending()
        elif p == "2":
            proses_booking()
        elif p == "3":
            kunci_jadwal()
        elif p == "4":
            print(locked_schedule)
        elif p == "5":
            break


def lihat_pending():
    if not pending_bookings:
        print("Tidak ada booking pending")
        return

    for idx, b in enumerate(pending_bookings):
        print(
            idx,
            b["member_id"],
            b["nama_lapangan"],
            b["jadwal"],
            b["status"]
        )


def proses_booking():
    lihat_pending()

    if not pending_bookings:
        return

    idx = int(input("Pilih nomor booking: "))

    if idx >= len(pending_bookings):
        return

    aksi = input("ACC (a) / Tolak (t): ")

    b = pending_bookings[idx]

    if aksi.lower() == 'a':
        b["status"] = "Di-ACC"
        locked_schedule.append(
            (b["lapangan"], b["jadwal"])
        )
        print("Booking di-ACC.")

    elif aksi.lower() == 't':
        b["status"] = "Ditolak"
        # refund saldo jika ditolak
        members_db[b["member_id"]]["saldo"] += b["harga"]
        print("Booking ditolak, saldo dikembalikan.")

    pending_bookings.pop(idx)


def kunci_jadwal():
    tampil_lapangan()
    lap = input("Pilih lapangan: ")
    jam = input("Masukkan jadwal: ")

    if (lap, jam) not in locked_schedule:
        locked_schedule.append((lap, jam))
        print("Jadwal dikunci.")


# ====================
# MAIN LOGIN SYSTEM
# ====================

while True:
    print("\n===== LOGIN SYSTEM =====")
    print("1. Login Member")
    print("2. Login Resepsionis")
    print("3. Keluar")

    pilih = input("Pilih: ")

    if pilih == "1":
        login_member()

    elif pilih == "2":
        login_resepsionis()

    elif pilih == "3":
        print("Program selesai")
        break
