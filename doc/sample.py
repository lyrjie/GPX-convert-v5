import re
from datetime import datetime

def dm_to_dd(degrees, minutes):
    return degrees + minutes / 60.0

def parse_line(line):
    pattern = re.compile(r"(\d+)\s+([NS])\s+(\d+)°(\d+\.\d+)′\s+([EW])\s+(\d+)°(\d+\.\d+)′")
    match = pattern.match(line.strip())
    if not match:
        return None
    point_num = match.group(1)
    lat_dir = match.group(2)
    lat_deg = int(match.group(3))
    lat_min = float(match.group(4))
    lon_dir = match.group(5)
    lon_deg = int(match.group(6))
    lon_min = float(match.group(7))

    lat = dm_to_dd(lat_deg, lat_min)
    lon = dm_to_dd(lon_deg, lon_min)
    if lat_dir == 'S':
        lat = -lat
    if lon_dir == 'W':
        lon = -lon
    return point_num, lat, lon

def create_gpx(points):
    header = '<?xml version="1.0" encoding="UTF-8" standalone="no" ?>\n'
    header += '<gpx version="1.1" creator="PythonGPXGenerator" xmlns="http://www.topografix.com/GPX/1/1">\n'

    wpts = ""
    for i, (num, lat, lon) in enumerate(points):
        wpts += f'  <wpt lat="{lat:.6f}" lon="{lon:.6f}">\n'
        wpts += f'    <name>{num}</name>\n'
        wpts += f'    <desc>Point {num}</desc>\n'
        if i == 0:
            wpts += '    <type>Start</type>\n'
        else:
            wpts += '    <type>Waypoint</type>\n'
        wpts += '  </wpt>\n'

    rte_header = '  <rte>\n'
    rte_footer = '  </rte>\n'
    rtepts = ""
    for num, lat, lon in points:
        rtepts += f'    <rtept lat="{lat:.6f}" lon="{lon:.6f}"><name>{num}</name></rtept>\n'

    footer = '</gpx>\n'
    return header + wpts + rte_header + rtepts + rte_footer + footer

def main():
    print("Вставьте блок точек (несколько строк) и завершите ввод пустой строкой.")
    print("Пример строки: 01 N 60°08.910′ E 030°34.915′")
    print("После вставки нажмите Enter на пустой строке.")

    lines = []
    while True:
        try:
            line = input()
        except EOFError:
            break
        if not line:
            break
        lines.append(line)

    points = []
    for line in lines:
        parsed = parse_line(line)
        if parsed:
            points.append(parsed)
        else:
            print(f"Некорректный формат строки: {line}")

    if not points:
        print("Нет корректных точек для генерации GPX.")
        return

    gpx_text = create_gpx(points)
    now = datetime.now()
    filename = now.strftime("route_%d-%m-%Y_%H-%M.gpx")
    with open(filename, "w", encoding="utf-8") as f:
        f.write(gpx_text)

    print(f"GPX файл создан: {filename}")

if __name__ == "__main__":
    main()
