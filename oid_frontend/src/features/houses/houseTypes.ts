export interface House {
  id: number;
  name: string;
  address: string;
  flatCount:number;
  roomCount:number;
  rentedRoomCourt:number
}

export interface CreateHouse {
  name: string;
  address: string;
}