"""Punto de entrada de poke_api aplicando buenas prácticas PEP 8.

Autor: Axel Hernandez
"""

import requests

from paquete_1 import (
    extraer_resumen_pokemon,
    obtener_datos,
    obtener_pokemon,
)
from paquete_2 import (
    imprimir_color,
    mostrar_pokemon,
    mostrar_recursos_api,
)

POKEAPI_ROOT_URL = "https://pokeapi.co/api/v2/"


def main(
    nombre_pokemon: str = "pikachu",
    entrenador: str = "Axel Hernandez",
) -> int:
    """Consulta PokeAPI, resume un Pokémon y lo muestra con color."""
    imprimir_color(f"Entrenador: {entrenador}", "cyan")
    try:
        recursos = obtener_datos(POKEAPI_ROOT_URL)
        mostrar_recursos_api(recursos)

        datos_pokemon = obtener_pokemon(nombre_pokemon)
        resumen = extraer_resumen_pokemon(datos_pokemon)
        mostrar_pokemon(resumen)
        return 0
    except requests.RequestException as error:
        imprimir_color(
            f"No se pudo conectar con PokeAPI: {error}",
            "red",
        )
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
