"""Módulo 1 del paquete 1: peticiones HTTP genéricas.

Autor: Axel Hernandez
"""

import requests


def obtener_datos(url: str, timeout: int = 10) -> dict:
    """Realiza una petición GET y devuelve la respuesta en formato dict."""
    if not url or not url.strip():
        raise ValueError("La URL no puede estar vacía.")

    respuesta = requests.get(url, timeout=timeout)
    respuesta.raise_for_status()
    return respuesta.json()
