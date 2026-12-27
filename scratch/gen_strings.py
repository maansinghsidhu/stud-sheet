import os

locales_strings = {
    "es": {
        "app_name": "StudSheet",
        "shortcut_new_room_short": "Nueva habitacion",
        "shortcut_new_room_long": "Nueva habitacion de pladur",
        "shortcut_metal_stud_short": "Perfiles metalicos",
        "shortcut_metal_stud_long": "Pared de perfiles metalicos",
        "shortcut_mud_check_short": "Control de pasta",
        "shortcut_mud_check_long": "Control de pasta y cinta",
        "widget_description": "Conteo en vivo de placas de yeso, masilla y perfileria para tu obra."
    },
    "pt-rBR": {
        "app_name": "StudSheet",
        "shortcut_new_room_short": "Novo comodo",
        "shortcut_new_room_long": "Novo comodo de drywall",
        "shortcut_metal_stud_short": "Studs metalicos",
        "shortcut_metal_stud_long": "Parede de stud metalico",
        "shortcut_mud_check_short": "Checagem de massa",
        "shortcut_mud_check_long": "Checagem de massa e fita",
        "widget_description": "Contagem em tempo real de chapas de drywall, massa e perfis."
    },
    "fr": {
        "app_name": "StudSheet",
        "shortcut_new_room_short": "Nouvelle piece",
        "shortcut_new_room_long": "Nouvelle piece de placo",
        "shortcut_metal_stud_short": "Montants metal",
        "shortcut_metal_stud_long": "Cloison montants metalliques",
        "shortcut_mud_check_short": "Controle enduit",
        "shortcut_mud_check_long": "Controle enduit et bande",
        "widget_description": "Comptage en direct des plaques de platre, enduit et montants."
    },
    "de": {
        "app_name": "StudSheet",
        "shortcut_new_room_short": "Neuer Raum",
        "shortcut_new_room_long": "Neuer Trockenbau-Raum",
        "shortcut_metal_stud_short": "Metallstaender",
        "shortcut_metal_stud_long": "Metallstaenderwand",
        "shortcut_mud_check_short": "Spachtel-Check",
        "shortcut_mud_check_long": "Spachtel &amp; Band Check",
        "widget_description": "Echtzeit-Berechnung von Gipskartonplatten, Spachtelmasse und Staendern."
    },
    "it": {
        "app_name": "StudSheet",
        "shortcut_new_room_short": "Nuova stanza",
        "shortcut_new_room_long": "Nuova stanza in cartongesso",
        "shortcut_metal_stud_short": "Profili metallici",
        "shortcut_metal_stud_long": "Parete in profili metallici",
        "shortcut_mud_check_short": "Controllo stucco",
        "shortcut_mud_check_long": "Controllo stucco e nastro",
        "widget_description": "Conteggio in tempo reale di lastre di cartongesso, stucco e montanti."
    },
    "ja": {
        "app_name": "StudSheet",
        "shortcut_new_room_short": "Shinki room",
        "shortcut_new_room_long": "Drywall room",
        "shortcut_metal_stud_short": "Metal stud",
        "shortcut_metal_stud_long": "Metal stud wall",
        "shortcut_mud_check_short": "Mud check",
        "shortcut_mud_check_long": "Mud and tape check",
        "widget_description": "Live drywall sheets, joint compound, and stud framing count."
    },
    "ko": {
        "app_name": "StudSheet",
        "shortcut_new_room_short": "New room",
        "shortcut_new_room_long": "Drywall room",
        "shortcut_metal_stud_short": "Metal stud",
        "shortcut_metal_stud_long": "Metal stud wall",
        "shortcut_mud_check_short": "Mud check",
        "shortcut_mud_check_long": "Mud and tape check",
        "widget_description": "Live drywall sheets, joint compound, and stud framing count."
    },
    "zh-rCN": {
        "app_name": "StudSheet",
        "shortcut_new_room_short": "New room",
        "shortcut_new_room_long": "Drywall room",
        "shortcut_metal_stud_short": "Metal stud",
        "shortcut_metal_stud_long": "Metal stud wall",
        "shortcut_mud_check_short": "Mud check",
        "shortcut_mud_check_long": "Mud and tape check",
        "widget_description": "Live drywall sheets, joint compound, and stud framing count."
    },
    "hi": {
        "app_name": "StudSheet",
        "shortcut_new_room_short": "New room",
        "shortcut_new_room_long": "Drywall room",
        "shortcut_metal_stud_short": "Metal stud",
        "shortcut_metal_stud_long": "Metal stud wall",
        "shortcut_mud_check_short": "Mud check",
        "shortcut_mud_check_long": "Mud and tape check",
        "widget_description": "Live drywall sheets, joint compound, and stud framing count."
    },
    "in": {
        "app_name": "StudSheet",
        "shortcut_new_room_short": "Ruangan Baru",
        "shortcut_new_room_long": "Ruangan Drywall Baru",
        "shortcut_metal_stud_short": "Rangka Metal",
        "shortcut_metal_stud_long": "Dinding Rangka Metal",
        "shortcut_mud_check_short": "Cek Kompon",
        "shortcut_mud_check_long": "Cek Kompon &amp; Pita",
        "widget_description": "Hitung jumlah papan gypsum, kompon, dan rangka secara real-time."
    },
    "tr": {
        "app_name": "StudSheet",
        "shortcut_new_room_short": "Yeni Oda",
        "shortcut_new_room_long": "Yeni Alcipan Odasi",
        "shortcut_metal_stud_short": "Metal Profil",
        "shortcut_metal_stud_long": "Metal Profil Duvar",
        "shortcut_mud_check_short": "Alci Kontrolu",
        "shortcut_mud_check_long": "Alci &amp; Bandaj Kontrolu",
        "widget_description": "Aktif metrajiniz icin alcipan levha, macun ve profil sayimi."
    },
    "ar": {
        "app_name": "StudSheet",
        "shortcut_new_room_short": "New room",
        "shortcut_new_room_long": "Drywall room",
        "shortcut_metal_stud_short": "Metal stud",
        "shortcut_metal_stud_long": "Metal stud wall",
        "shortcut_mud_check_short": "Mud check",
        "shortcut_mud_check_long": "Mud and tape check",
        "widget_description": "Live drywall sheets, joint compound, and stud framing count."
    }
}

base_dir = r"D:\App Factory\apps\stud-sheet"

for locale, strings in locales_strings.items():
    folder_name = f"values-{locale}"
    res_dir = os.path.join(base_dir, "app", "src", "main", "res", folder_name)
    os.makedirs(res_dir, exist_ok=True)
    xml_content = '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
    for k, v in strings.items():
        xml_content += f'    <string name="{k}">{v}</string>\n'
    xml_content += '</resources>\n'
    with open(os.path.join(res_dir, "strings.xml"), "w", encoding="utf-8") as f:
        f.write(xml_content)

print("Strings XML generated successfully.")
