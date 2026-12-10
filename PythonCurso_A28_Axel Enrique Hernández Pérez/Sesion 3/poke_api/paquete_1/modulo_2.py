"""Módulo 2 del paquete 1: consultas específicas de Pokémon.

Autor: Axel Hernandez
"""

from paquete_1.modulo_1 import obtener_datos

POKEAPI_POKEMON_URL = "https://pokeapi.co/api/v2/pokemon/"


def obtener_pokemon(nombre: str, timeout: int = 10) -> dict:
    """Consulta los datos completos de un Pokémon por nombre o ID."""
    nombre_limpio = nombre.strip().lower()
    if not nombre_limpio:
        raise ValueError("El nombre del Pokémon no puede estar vacío.")

    url = f"{POKEAPI_POKEMON_URL}{nombre_limpio}"
    return obtener_datos(url, timeout=timeout)


def extraer_resumen_pokemon(datos: dict) -> dict:
    """Extrae los campos principales de un Pokémon desde el JSON."""
    tipos = [
        elemento["type"]["name"]
        for elemento in datos.get("types", [])
        if "type" in elemento
    ]
    habilidades = [
        elemento["ability"]["name"]
        for elemento in datos.get("abilities", [])
        if "ability" in elemento
    ]

    return {
        "id": datos.get("id"),
        "nombre": datos.get("name", "desconocido"),
        "altura": datos.get("height", 0),
        "peso": datos.get("weight", 0),
        "tipos": tipos,
        "habilidades": habilidades,
    }
