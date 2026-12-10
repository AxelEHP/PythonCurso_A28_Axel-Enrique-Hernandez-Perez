"""Módulo 2 del paquete 2: formato de salida para datos de PokeAPI.

Autor: Axel Hernandez
"""

from paquete_2.modulo_1 import imprimir_color


def mostrar_recursos_api(datos: dict, limite: int = 5) -> None:
    """Muestra los primeros endpoints disponibles en la raíz de la API."""
    imprimir_color("=== Recursos disponibles en PokeAPI ===", "cyan")
    claves = list(datos.keys())[:limite]
    for clave in claves:
        imprimir_color(f"- {clave}: {datos[clave]}", "white")


def mostrar_pokemon(resumen: dict) -> None:
    """Muestra en consola el resumen formateado de un Pokémon."""
    nombre = str(resumen.get("nombre", "")).capitalize()
    imprimir_color(f"\n=== Pokémon: {nombre} ===", "yellow")
    imprimir_color(f"ID: {resumen.get('id')}", "green")
    imprimir_color(f"Altura: {resumen.get('altura')}", "blue")
    imprimir_color(f"Peso: {resumen.get('peso')}", "blue")

    tipos = ", ".join(resumen.get("tipos", [])) or "N/A"
    habilidades = ", ".join(resumen.get("habilidades", [])) or "N/A"
    imprimir_color(f"Tipos: {tipos}", "magenta")
    imprimir_color(f"Habilidades: {habilidades}", "green")
