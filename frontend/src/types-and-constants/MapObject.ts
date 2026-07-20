export interface MapObject {
    id: number;
    name: string;
    openingHours: string | null;
    link: string | null;
    latitude: number;
    longitude: number;
    rating: number | null;
    scorePoints: number;
    isAchievement: boolean | null;
    category?: string | null;
    // OfficialBuilding
    type?: string | null;
    // Restaurant
    menu?: string | null;
    // Park & Sights
    description?: string | null;
    // Park
    dogsLeashed?: boolean | null;
    areaSize?: number | null;
    events?: string[] | null;
    imageUrl?: string | null;
}