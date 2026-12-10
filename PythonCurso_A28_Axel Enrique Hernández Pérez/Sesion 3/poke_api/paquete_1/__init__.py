"""Paquete 1: utilidades de consulta a la API de Pokémon.

Autor: Axel Hernandez
"""

from paquete_1.modulo_1 import obtener_datos
from paquete_1.modulo_2 import (
    extraer_resumen_pokemon,
    obtener_pokemon,
)

__all__ = [
    "obtener_datos",
    "obtener_pokemon",
    "extraer_resumen_pokemon",
]
