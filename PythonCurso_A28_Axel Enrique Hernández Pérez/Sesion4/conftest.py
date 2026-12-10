"""Configuración de rutas para ejecutar pytest dentro de Sesion4.

Autor: Axel Hernandez
"""

from pathlib import Path
import sys

SESION_4_DIR = Path(__file__).resolve().parent
RAIZ_DIR = SESION_4_DIR.parent

for ruta in (RAIZ_DIR, SESION_4_DIR):
    if str(ruta) not in sys.path:
        sys.path.insert(0, str(ruta))
